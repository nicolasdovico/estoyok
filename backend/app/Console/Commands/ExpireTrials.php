<?php

namespace App\Console\Commands;

use App\Mail\SubscriptionCanceledMail;
use App\Models\User;
use App\Services\PushNotificationService;
use Exception;
use Illuminate\Console\Command;
use Illuminate\Support\Facades\Log;
use Illuminate\Support\Facades\Mail;

class ExpireTrials extends Command
{
    /**
     * The name and signature of the console command.
     *
     * @var string
     */
    protected $signature = 'subscriptions:expire-trials';

    /**
     * The console command description.
     *
     * @var string
     */
    protected $description = 'Expirar pruebas gratuitas vencidas no renovadas y actualizar estado a canceled';

    /**
     * Execute the console command.
     */
    public function handle(PushNotificationService $pushService)
    {
        $this->info('Iniciando verificación de pruebas gratuitas vencidas...');

        // 1. Pruebas directas (sin tarjeta) vencidas inmediatamente
        // 2. Pruebas de Google Play vencidas con más de 24 horas de margen sin haber sincronizado pago activo
        $expiredUsers = User::whereNotNull('trial_ends_at')
            ->where(function ($query) {
                $query->where('subscription_status', 'trialing')
                    ->where(function ($q) {
                        $q->where(function ($sub) {
                            $sub->whereIn('subscription_provider', ['trial', 'free_reverse_trial'])
                                ->where('trial_ends_at', '<=', now());
                        })->orWhere(function ($sub) {
                            $sub->where('subscription_provider', 'google_play')
                                ->where('trial_ends_at', '<=', now()->subHours(24));
                        })->orWhere(function ($sub) {
                            $sub->whereNull('subscription_provider')
                                ->where('trial_ends_at', '<=', now());
                        });
                    });
            })
            ->orWhere(function ($query) {
                $query->where('subscription_provider', 'google_play')
                    ->where('subscription_status', 'active')
                    ->whereNotNull('trial_ends_at')
                    ->where('trial_ends_at', '<=', now()->subHours(24))
                    ->where(function ($q) {
                        $q->whereNull('billing_cycle_ends_at')
                            ->orWhere('billing_cycle_ends_at', '<=', now());
                    });
            })
            ->get();

        $count = 0;
        $adminEmail = config('mail.admin_notification_email');

        foreach ($expiredUsers as $user) {
            try {
                $user->update([
                    'subscription_status' => 'canceled',
                    'is_premium' => false,
                ]);

                // Notificar al usuario por Push (con fallback a Email)
                $pushSent = false;
                $userTitle = '🛡️ Tu prueba de 7 días finalizó';
                $userBody = 'Las alertas automáticas por WhatsApp quedaron pausadas. Activá Estoy Ok Premium para seguir cuidando a tu familia.';
                if (!empty($user->expo_push_token)) {
                    try {
                        $pushSent = $pushService->sendPush($user->expo_push_token, $userTitle, $userBody, [
                            'type' => 'trial_expired',
                            'screen' => 'Premium',
                        ]);
                        if ($pushSent) {
                            $user->recordNudge('trial_expired', 'push');
                        }
                    } catch (Exception $e) {
                        Log::warning("No se pudo enviar push de expiración al usuario {$user->id}: " . $e->getMessage());
                    }
                }
                if (!$pushSent && !empty($user->email)) {
                    try {
                        Mail::raw("{$userTitle}\n\n{$userBody}\n\nAbrí Estoy Ok para activar tu plan: https://estoyok24.com/descargar", function ($message) use ($user, $userTitle) {
                            $message->to($user->email)->subject($userTitle);
                        });
                        $user->recordNudge('trial_expired', 'email');
                    } catch (Exception $e) {
                        Log::warning("No se pudo enviar email de expiración al usuario {$user->id}: " . $e->getMessage());
                    }
                }

                // Notificar al administrador
                if (!empty($adminEmail)) {
                    try {
                        $activePremium = User::where('is_premium', true)->count();
                        Mail::to($adminEmail)->send(new SubscriptionCanceledMail($user, 'Período de prueba vencido sin confirmación de pago', $activePremium));
                    } catch (Exception $e) {
                        Log::warning("No se pudo enviar notificación de baja de prueba al administrador: " . $e->getMessage());
                    }
                }

                $count++;
            } catch (Exception $e) {
                Log::error("Error expirando prueba para usuario ID {$user->id}: " . $e->getMessage());
            }
        }

        $this->info("Se procesaron y cancelaron {$count} pruebas gratuitas vencidas.");
        return Command::SUCCESS;
    }
}

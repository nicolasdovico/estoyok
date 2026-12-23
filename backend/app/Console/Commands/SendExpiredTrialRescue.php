<?php

namespace App\Console\Commands;

use App\Models\User;
use App\Services\PushNotificationService;
use Exception;
use Illuminate\Console\Command;
use Illuminate\Support\Facades\Cache;
use Illuminate\Support\Facades\Log;
use Illuminate\Support\Facades\Mail;

class SendExpiredTrialRescue extends Command
{
    protected $signature = 'users:send-expired-trial-rescue {--dry-run : Solo lista los usuarios sin enviar}';

    protected $description = 'Envía campaña de rescate (Push + Email) a usuarios cuyo free_reverse_trial expiró';

    public function handle(PushNotificationService $pushService): int
    {
        $dryRun = (bool) $this->option('dry-run');

        $candidates = User::where('subscription_provider', 'free_reverse_trial')
            ->where('subscription_status', 'canceled')
            ->where('is_premium', false)
            ->with(['emergencyContacts', 'devices'])
            ->get();

        $this->info("Candidatos encontrados: {$candidates->count()}");

        $pushSent = 0;
        $emailSent = 0;
        $skipped = 0;

        foreach ($candidates as $user) {
            $cacheKey = "expired_trial_rescue_user_{$user->id}";
            if (Cache::has($cacheKey)) {
                $skipped++;
                continue;
            }

            $firstName = explode(' ', trim($user->name ?: ''))[0] ?: 'Hola';
            $contactName = $user->emergencyContacts->first()?->name ?: 'tu familiar';

            $pushTitle = "⚠️ {$firstName}, tu escudo de WhatsApp está pausado";
            $pushBody = "{$contactName} ya no recibe tus alertas automáticas por WhatsApp. Reactivá tu plan en Google Play para volver a proteger a tu familia.";
            $pushData = ['type' => 'expired_trial_rescue', 'screen' => 'Premium'];

            $emailSubject = "{$firstName}, las alertas por WhatsApp para {$contactName} están pausadas";
            $emailBody = "Hola {$firstName},\n\n"
                . "Tu prueba gratuita de 7 días en Estoy Ok finalizó, por lo que las alertas automáticas por WhatsApp hacia {$contactName} quedaron pausadas.\n\n"
                . "Mientras tu plan esté inactivo, si no confirmás tu bienestar diario o activás el SOS, tus contactos no recibirán el aviso automático por WhatsApp.\n\n"
                . "Podés reactivar tu cobertura completa en segundos desde Google Play:\n"
                . "https://estoyok24.com/descargar\n\n"
                . "Si tenés alguna duda, respondé este correo y te ayudamos.\n\n"
                . "Un saludo,\nEl equipo de Estoy Ok";

            if ($dryRun) {
                $this->line("[DRY-RUN] #{$user->id} {$user->email} (contacto: {$contactName})");
                continue;
            }

            $didSendAny = false;

            // 1. Push a tokens activos
            $tokens = collect([$user->expo_push_token])
                ->merge($user->devices->where('is_active', true)->pluck('push_token'))
                ->filter(fn ($t) => is_string($t) && trim($t) !== '')
                ->unique()
                ->values();

            $userPushOk = false;
            foreach ($tokens as $token) {
                if ($pushService->sendPush($token, $pushTitle, $pushBody, $pushData)) {
                    $userPushOk = true;
                }
            }
            if ($userPushOk) {
                $pushSent++;
                $didSendAny = true;
                $user->recordNudge('expired_trial_rescue', 'push');
            }

            // 2. Email vía Resend
            if (!empty($user->email)) {
                try {
                    Mail::raw($emailBody, function ($message) use ($user, $emailSubject) {
                        $message->to($user->email)->subject($emailSubject);
                    });
                    $emailSent++;
                    $didSendAny = true;
                    $user->recordNudge('expired_trial_rescue', 'email');
                } catch (Exception $e) {
                    Log::warning("Error enviando email de rescate a {$user->email}: " . $e->getMessage());
                }
            }

            if ($didSendAny) {
                Cache::put($cacheKey, true, now()->addDays(30));
            }
        }

        $this->info("Resumen -> Push: {$pushSent}, Emails: {$emailSent}, Omitidos (ya enviados): {$skipped}");

        return Command::SUCCESS;
    }
}

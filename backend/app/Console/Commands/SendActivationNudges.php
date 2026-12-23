<?php

namespace App\Console\Commands;

use App\Models\User;
use App\Services\PushNotificationService;
use Exception;
use Illuminate\Console\Command;
use Illuminate\Support\Facades\Cache;
use Illuminate\Support\Facades\Log;
use Illuminate\Support\Facades\Mail;

class SendActivationNudges extends Command
{
    /**
     * The name and signature of the console command.
     *
     * @var string
     */
    protected $signature = 'users:send-activation-nudges';

    /**
     * The console command description.
     *
     * @var string
     */
    protected $description = 'Envía notificaciones push automáticas de activación temprana y nutrición para nuevos usuarios';

    /**
     * Execute the console command.
     */
    public function handle(PushNotificationService $pushService): int
    {
        $this->info('Iniciando evaluación de nudges de activación temprana...');

        $now = now();
        $sentCount = 0;

        // Candidatos: Usuarios creados en los últimos 8 días con token push o email para cascada
        $candidates = User::where('created_at', '>=', $now->copy()->subDays(8))
            ->where(function ($q) {
                $q->where(function ($sub) {
                    $sub->whereNotNull('expo_push_token')
                        ->where('expo_push_token', '!=', '');
                })->orWhere(function ($sub) {
                    $sub->whereNotNull('email')
                        ->where('email', '!=', '');
                });
            })
            ->with(['emergencyContacts', 'circles', 'devices'])
            ->get();

        foreach ($candidates as $user) {
            try {
                if ($user->isInQuietHours()) {
                    continue;
                }

                $minutesSinceCreation = $user->created_at->diffInMinutes($now);
                $hoursSinceCreation = $user->created_at->diffInHours($now);
                $firstName = explode(' ', trim($user->name ?: ''))[0] ?: 'Hola';

                // Nudge 1: Si nunca hizo check-in (A partir de los 45 minutos para rescatar al usuario caliente de Meta Ads)
                if ($minutesSinceCreation >= 45 && is_null($user->last_check_in_at)) {
                    $cacheKey = "activation_nudge_1h_user_{$user->id}";
                    if (!Cache::has($cacheKey)) {
                        $title = "👋 ¡Hola {$firstName}!";
                        $body = "Tu botón Estoy OK está listo. Tocalo para confirmar tu bienestar y activar tu escudo diario.";
                        $data = ['type' => 'activation_checkin', 'screen' => 'Panel'];

                        $sent = $this->sendPushToUser($user, $pushService, $title, $body, $data);
                        $this->info("Nudge de primer check-in enviado a: {$user->email} - Resultado: " . ($sent ? 'EXITOSO' : 'FALLIDO'));
                        if ($sent) {
                            Cache::put($cacheKey, true, now()->addDays(14));
                            $user->recordNudge('activation_checkin', 'push');
                            $sentCount++;
                            continue;
                        }
                    } else {
                        $this->info("Nudge de primer check-in ya enviado a: {$user->email} (en cache)");
                    }
                }

                // Nudge 2: A partir de las 12 horas si no tiene contactos de emergencia cargados
                if ($hoursSinceCreation >= 12 && $user->emergencyContacts->isEmpty()) {
                    $cacheKey = "activation_nudge_12h_user_{$user->id}";
                    if (!Cache::has($cacheKey)) {
                        $title = "🛡️ {$firstName}, ¿quién te cuidará?";
                        $body = "Agregá a tu contacto de confianza en Ajustes para avisarle automáticamente por WhatsApp si te pasa algo.";
                        $data = ['type' => 'activation_contact', 'screen' => 'Ajustes'];

                        if ($this->sendPushToUser($user, $pushService, $title, $body, $data)) {
                            Cache::put($cacheKey, true, now()->addDays(14));
                            $user->recordNudge('activation_contact', 'push');
                            $sentCount++;
                            $this->info("Nudge de contactos de emergencia enviado a: {$user->email}");
                            continue;
                        }
                    }
                }

                // Nudge 3: A partir de las 24 horas si no es Premium y no ha usado su trial
                if ($hoursSinceCreation >= 24 && !$user->is_premium && !$user->has_used_trial) {
                    $cacheKey = "activation_nudge_24h_user_{$user->id}";
                    if (!Cache::has($cacheKey)) {
                        $title = "⚡ Probá Estoy Ok Premium Gratis";
                        $body = "Tenés 7 días sin cargo para activar WhatsApp automático, SOS de bolsillo y detección de choques.";
                        $data = ['type' => 'activation_trial', 'screen' => 'Premium'];

                        if ($this->sendPushToUser($user, $pushService, $title, $body, $data)) {
                            Cache::put($cacheKey, true, now()->addDays(14));
                            $user->recordNudge('activation_trial', 'push');
                            $sentCount++;
                            $this->info("Nudge de oferta de Trial enviado a: {$user->email}");
                            continue;
                        }
                    }
                }

                // Nudge 3b (Reverse Trial): Si está en prueba gratuita y faltan 48 hs o menos para el vencimiento (o han pasado 120 horas)
                if ($user->subscription_status === 'trialing' && $user->trial_ends_at && $user->trial_ends_at->isFuture()) {
                    $hoursRemaining = now()->diffInHours($user->trial_ends_at, false);
                    if ($hoursRemaining <= 48 && $hoursRemaining > 0) {
                        $cacheKey = "activation_nudge_trial_expiring_user_{$user->id}";
                        $contactName = $user->emergencyContacts->first()?->name ?: 'tu familiar';
                        $title = "🛡️ Tu prueba de regalo termina pronto";
                        $body = "Te quedan menos de 48 hs de Estoy Ok Premium. Asegurá tu plan para seguir cuidando a {$contactName} sin interrupciones.";
                        $data = ['type' => 'activation_trial_expiring', 'screen' => 'Premium'];

                        if ($this->dispatchNudge($user, $pushService, $cacheKey, $title, $body, $data, true)) {
                            $sentCount++;
                            $this->info("Nudge de vencimiento de Reverse Trial enviado a: {$user->email}");
                        }
                    }
                }

                // Drip Día 2 (48h): Invitar a crear Zona Segura si aún no tiene círculos
                if ($hoursSinceCreation >= 48 && $user->circles->isEmpty()) {
                    $cacheKey = "activation_drip_day2_zone_user_{$user->id}";
                    $contactName = $user->emergencyContacts->first()?->name ?: 'tu familiar';
                    $title = "📍 ¿Y si {$contactName} llega tarde?";
                    $body = "Creá una Zona Segura 'Casa' en el mapa para recibir avisos automáticos de llegada y salida sin mensajes.";
                    $data = ['type' => 'drip_safe_zone', 'screen' => 'Mapa'];

                    if ($this->dispatchNudge($user, $pushService, $cacheKey, $title, $body, $data, true)) {
                        $sentCount++;
                        $this->info("Drip Día 2 (Zona Segura) enviado a: {$user->email}");
                    }
                }

                // Drip Día 3 (72h): Invitar a sumar segundo contacto de respaldo si solo tiene 1
                if ($hoursSinceCreation >= 72 && $user->emergencyContacts->count() === 1) {
                    $cacheKey = "activation_drip_day3_backup_user_{$user->id}";
                    $contactName = $user->emergencyContacts->first()?->name ?: 'tu contacto';
                    $title = "🛡️ ¿Y si {$contactName} no puede atender?";
                    $body = "Sumá un segundo contacto de respaldo (hijo/a, pareja o amigo) para reforzar tu red de seguridad.";
                    $data = ['type' => 'drip_backup_contact', 'screen' => 'Panel'];

                    if ($this->dispatchNudge($user, $pushService, $cacheKey, $title, $body, $data, false)) {
                        $sentCount++;
                        $this->info("Drip Día 3 (Contacto respaldo) enviado a: {$user->email}");
                    }
                }

                // Drip Día 4 (96h): Protección vehicular y velocidad
                if ($hoursSinceCreation >= 96) {
                    $cacheKey = "activation_drip_day4_vehicle_user_{$user->id}";
                    $title = "🚗 Monitoreo en ruta activo";
                    $body = "Estoy Ok cuida a tu familia en movimiento con alertas de velocidad y detección de impacto por Fuerza G.";
                    $data = ['type' => 'drip_vehicle', 'screen' => 'Vehiculo'];

                    if ($this->dispatchNudge($user, $pushService, $cacheKey, $title, $body, $data, false)) {
                        $sentCount++;
                        $this->info("Drip Día 4 (Vehículo) enviado a: {$user->email}");
                    }
                }

                // Nudge 4: A las 72 horas si lleva más de 48 horas sin reportar bienestar
                if ($hoursSinceCreation >= 72 && (is_null($user->last_check_in_at) || $user->last_check_in_at->diffInHours($now) >= 48)) {
                    $cacheKey = "activation_nudge_72h_user_{$user->id}";
                    if (!Cache::has($cacheKey)) {
                        $title = "💚 Tranquilidad para los que te quieren";
                        $body = "Un solo toque al día mantiene al día tu tranquilidad. Ingresá y dejá tu reporte de hoy.";
                        $data = ['type' => 'activation_retention', 'screen' => 'Panel'];

                        if ($pushService->sendPush($user->expo_push_token, $title, $body, $data)) {
                            Cache::put($cacheKey, true, now()->addDays(14));
                            $user->recordNudge('activation_retention', 'push');
                            $sentCount++;
                            $this->info("Nudge de reenganche enviado a: {$user->email}");
                        }
                    }
                }
            } catch (Exception $e) {
                Log::error("Error enviando activation nudge a usuario {$user->id}: " . $e->getMessage());
            }
        }

        $this->info("Proceso completado. Se enviaron {$sentCount} nudges de activación.");
        return 0;
    }

    /**
     * Envía nudge por Push y, si no tiene token o falla y $emailFallback=true, hace cascada a Email.
     */
    private function dispatchNudge(
        User $user,
        PushNotificationService $pushService,
        string $cacheKey,
        string $title,
        string $body,
        array $data,
        bool $emailFallback = false
    ): bool {
        if (Cache::has($cacheKey)) {
            return false;
        }

        $sent = false;
        $channel = null;
        if (!empty($user->expo_push_token)) {
            $sent = $pushService->sendPush($user->expo_push_token, $title, $body, $data);
            if ($sent) {
                $channel = 'push';
            }
        }

        if (!$sent && $emailFallback && !empty($user->email)) {
            try {
                Mail::raw("{$title}\n\n{$body}\n\nAbrí Estoy Ok para continuar: https://estoyok24.com/descargar", function ($message) use ($user, $title) {
                    $message->to($user->email)->subject($title);
                });
                $sent = true;
                $channel = 'email';
            } catch (Exception $e) {
                Log::warning("Fallback email fallido para usuario {$user->id}: " . $e->getMessage());
            }
        }

        if ($sent) {
            Cache::put($cacheKey, true, now()->addDays(14));
            $user->recordNudge($data['type'] ?? 'drip', $channel ?? 'push');
        }

        return $sent;
    }

    /**
     * Envía push al expo_push_token del usuario y/o a sus dispositivos activos en user_devices.
     */
    private function sendPushToUser(User $user, PushNotificationService $pushService, string $title, string $body, array $data): bool
    {
        $tokens = collect([$user->expo_push_token])
            ->merge(
                $user->devices
                    ->where('is_active', true)
                    ->pluck('push_token')
            )
            ->filter(fn ($t) => is_string($t) && trim($t) !== '')
            ->unique()
            ->values();

        $anySent = false;
        foreach ($tokens as $token) {
            if ($pushService->sendPush($token, $title, $body, $data)) {
                $anySent = true;
            }
        }

        return $anySent;
    }
}

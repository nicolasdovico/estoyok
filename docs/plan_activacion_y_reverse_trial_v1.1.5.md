# Plan de Conversión y Activación Progresiva — Versión 1.1.5 (v24)
**Estoy Ok: Localizador y Seguridad Familiar**  
**Fecha de Elaboración:** 25 de Noviembre de 2026  
**Objetivo Estratégico:** Convertir el 36,4% de usuarios que ya registran contacto de seguridad en suscriptores pagos de Google Play Billing mediante la eliminación de la fricción inicial de tarjeta ("Reverse Trial") y un embudo de nutrición progresivo en 3 tiempos.

---

## 1. Diagnóstico de la Cohorte v23 (1.1.4)

### Logro Clave:
* Con la implementación del paso guiado en Onboarding (`OnboardingContactStep.kt`) y la integración del selector nativo de contactos del celular (`ACTION_PICK`), la tasa de captura de contacto de emergencia creció del **4% al 36,4%** (16 de los primeros 44 usuarios cargaron a su familiar directo).

### Fricción Identificada:
* El **100% de los usuarios rechazó el Paywall de Google Play Billing** al finalizar el onboarding ("Continuar con versión básica gratuita").
* **Causa:** Pedir tarjeta de crédito en el minuto 1 de abrir la aplicación genera una barrera psicológica insalvable para el usuario frío adquirido por Meta Ads, antes de que el familiar notificado por WhatsApp haya interactuado o validado el servicio.

---

## 2. Los Dos Pilares de la Versión 1.1.5 (v24)

### Pilar A: "Reverse Trial" de 7 Días (Sin Tarjeta de Crédito)
En lugar de solicitar la tarjeta al inicio:
1. Al guardar el primer contacto de seguridad, el backend otorga automáticamente **7 días de acceso Premium completo sin requerir medio de pago**.
2. Diálogo de celebración inmediata:
   > *"🎉 ¡Escudo Activado! Te regalamos 7 días de Estoy Ok Premium sin tarjeta de crédito. Disfrutá de alertas automáticas por WhatsApp a [Nombre Familiar], SOS de bolsillo y zonas seguras."*
3. Durante esos 7 días, el usuario y su familiar experimentan el valor real de Estoy Ok en situaciones cotidianas.
4. Al día 5 y al día 7 (cuando expira el Reverse Trial), se activa la solicitud de suscripción a Google Play Billing ($4.99/mes o $35.99/año):
   > *"Tu prueba de regalo termina en 48 hs. Para seguir cuidando a [Nombre Familiar] sin interrupciones, asegurá tu plan en Google Play."*
   *(Efecto aversión a la pérdida: el usuario paga para no perder lo que ya usó y adoptó).*

---

### Pilar B: Nutrición Progresiva en 3 Tiempos (Inducción Post-Contacto)

Para evitar la sobrecarga cognitiva en la primera sesión, la inducción a las funciones críticas se distribuye estratégicamente:

```mermaid
flowchart TD
    A["Minuto 0: Registro de Contacto<br/>(Agenda nativa + WhatsApp enviado)"] --> B["Activar 7 Días Premium Gratis<br/>(Sin Tarjeta de Crédito)"]
    B --> C["12 Horas: Primer Check-in Diario<br/>(Botón 'Estoy OK' - 1 toque)"]
    C --> D["24 Horas: Crear Núcleo y Zona Segura<br/>(Perímetro Casa/Colegio en Mapa)"]
    D --> E["Día 5 a 7: Cierre de Suscripción en Google Play<br/>(Mantener el Escudo Activo)"]
```

#### Tiempo 1 — Minuto 0: Registro de Primer Contacto y Efecto WhatsApp
* **Acción:** El usuario selecciona a su familiar principal en la agenda.
* **Resultado:** WhatsApp oficial de bienvenida enviado al contacto + activación automática de los 7 días Premium en backend.
* **Barra de Progreso (`SecurityChecklistCard`):** Arranca automáticamente en **33% (1 de 3 completado)**.

#### Tiempo 2 — A las 12 Horas: El Hábito del Botón "Estoy OK"
* **Por qué primero:** Es la acción de menor esfuerzo cognitivo (1 solo toque).
* **Nudge Push / In-App:** 
  > *"👋 [Nombre], [Familiar] ya está en tu red. Tocá 'Estoy OK' hoy para probar tu primer reporte diario de bienestar."*
* **Acción en la app:** Al tocar el botón central con halo neón, el reloj de 24h inicia su cuenta y la barra de progreso avanza al **66% (2 de 3 completado)**.

#### Tiempo 3 — A las 24 Horas: Creación de Núcleo y Primera Zona Segura
* **Por qué segundo:** El usuario ya conoce la app y ahora aprovecha el GPS Premium de 7 días.
* **Nudge Push / In-App:**
  > *"📍 Protegé a [Familiar] cuando llegue a casa: Creá tu Núcleo y tu primera Zona Segura en el mapa."*
* **Acción en la app:** Flujo asistido que navega directo al mapa, permite nombrar la zona ("Casa") y fijar el radio de 150m.
* **Celebración:** La barra de progreso alcanza el **100%**.

#### Tiempo 4 — A las 48 Horas: Efecto Red Multi-Contacto ("Tranquilidad Compartida")
* **Fundamento Psicológico (K-Factor y Social Proof):**
  * Un solo contacto puede olvidarse de responder o demorar.
  * Cuando el usuario tiene **2 o 3 contactos** (ej. Pareja + Hijo/a o Madre + Hermano/a), la probabilidad de que al menos uno le diga *"Che, qué buena la app de Estoy Ok"* se triplica.
  * Además, psicológicamente, el usuario siente que su "red" ya es real y sólida.
* **Microcopy & Estímulo In-App / Push (48 hs):**
  > *"🛡️ ¿Y si [Familiar 1] no puede atender el celular? Agregá un segundo contacto de seguridad de respaldo (Hijo/a, Hermano/a o Amigo/a) para que tu escudo nunca falle."*
* **Componente en el Panel (`PanelScreen.kt`):**
  * Si `contacts_count == 1`: se muestra un chip / pastilla sutil debajo del primer contacto:
    * *"➕ Sumar contacto de respaldo (Recomendado 2/3)"* con selector de agenda directo.
  * Cada nuevo contacto añadido recibe de inmediato su WhatsApp oficial de presentación.

---

## 3. Especificación Técnica de Cambios

### Backend (Laravel 12 / PHP 8.4):
1. **`EmergencyContactController.php` (`store`):**
   * Verificar si `$user->has_used_trial == false` y `$user->trial_ends_at == null`.
   * Asignar:
     * `is_premium = true`
     * `trial_ends_at = now()->addDays(7)`
     * `has_used_trial = true`
     * `subscription_provider = 'free_reverse_trial'`
     * `subscription_status = 'active'`
2. **`SendActivationNudges.php` (Refuerzo de cadencia):**
   * **Nudge 12h:** Si tiene contacto pero `last_check_in_at == null`, invitar al toque del botón Estoy OK con mención del nombre del contacto cargado.
   * **Nudge 24h:** Si ya hizo check-in pero `circles_count == 0` o `zones_count == 0`, invitar a crear la primera Zona Segura.
   * **Nudge 120h (Día 5):** Aviso de proximidad de fin de prueba gratuita.
3. **`ExpireTrials.php`:**
   * Garantizar que los usuarios con `subscription_provider = 'free_reverse_trial'` expiren limpiamente a `is_premium = false` a los 7 días si no hay compra registrada en Google Play.

### Android Nativo (Jetpack Compose / Kotlin):
1. **`OnboardingContactStep.kt`:**
   * Sustituir la llamada a Google Play Billing por el diálogo de éxito del Reverse Trial: *"¡Escudo activado por 7 días sin tarjeta!"*.
2. **`PanelScreen.kt` & `SecurityChecklistCard.kt`:**
   * Integrar la barra de progreso reactiva:
     * Contacto listo $\rightarrow$ 33%.
     * Check-in listo $\rightarrow$ 66%.
     * Zona Segura lista $\rightarrow$ 100%.
   * Banner dorado adaptado: *"👑 Modo Premium de Regalo: te quedan X días [Asegurar Plan]"*.
3. **Control de Versión:**
   * Incrementar a `versionCode = 24`, `versionName = "1.1.5"`.

---

## 4. Métricas de Éxito para v24
* **Tasa de Activación del Escudo (Checklist 100%):** $> 20\%$ de los usuarios nuevos.
* **Conversión a Suscripción Google Play (Día 7):** $> 5\%$ de los usuarios que completaron el Reverse Trial.

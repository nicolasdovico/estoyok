# Plan Maestro de Activación Progresiva y Descompresión Visual (Reverse Trial 7 Días)
**Documento de Producto y Arquitectura de Conversión**  
**Versión de Aplicación:** v1.1.5 / v1.1.6  
**Fecha:** 30 de Noviembre de 2026  
**Estado:** Documento de Especificación (En revisión previa a implementación)

---

## 1. Diagnóstico del Problema: Sobrecarga Cognitiva Inmediata

A partir de la prueba en dispositivo real con la pantalla modal de bienvenida ([`docs/imagen3011.jpg`](file:///home/nicolas/aplicaciones/estoyok/docs/imagen3011.jpg)), se evidencia un cuello de botella clásico de producto conocido como **"The Feature Dump Paradox"** (Volcar todas las funcionalidades juntas en la cara del usuario):

```text
ESTADO ACTUAL (8 BLOQUES EN 1 PANTALLA):
┌────────────────────────────────────────────────────────┐
│ [BADGE: Regalo de Bienvenida · 7 Días]                 │
│ ¡Nicolás Dovico ya está en tu red!                    │
│ [TARJETA VERDE: Le acabamos de enviar un WhatsApp...] │
│ [TARJETA DORADA: Escudo Premium activo sin tarjeta]   │
│ Texto: Disfrutás de WhatsApp oficial, SOS, choques...  │
│ [TARJETA GRIS: Viñetas de SOS, Bienestar y Choque]    │
│ [TARJETA AZUL: Línea de tiempo Hoy -> Día 5 -> Día 7] │
│ [SELECTOR PLANES: Anual $2.99 vs Mensual $4.99]       │
│ [BOTÓN VERDE: Empezar prueba]                         │
│ [BOTÓN SECUNDARIO: Asegurar en Google Play]           │
└────────────────────────────────────────────────────────┘
```

### Por qué esta pantalla expulsa al usuario:
1. **Contradicción perceptual:** Se le dice en letras grandes *"Sin tarjeta de crédito / Gratis"*, pero inmediatamente abajo se le muestran cajas de precios en dólares (`$4.99 / mes` y `$2.99 / mes`). El usuario desconfía pensando: *"Al final me van a cobrar"*.
2. **Fatiga visual:** Obliga a hacer scroll en teléfonos de 720p (ej. Motorola g7/g8/e series, estándar en Argentina).
3. **Pérdida del Momento de Gratificación ("Ajá"):** El usuario acaba de cargar a su familiar. Ese instante debería ser de pura tranquilidad y celebración, no de análisis financiero ni de lectura de contratos.

---

## 2. Benchmark de la Industria: ¿Cómo captan y nutren los líderes?

### El caso Duolingo, Blinkist y Strava:
* **Duolingo:** No te explica la liga diamante, los duelos de amigos, el repaso de errores y los cuentos en el minuto 1. Te enseña **1 palabra** $\rightarrow$ festeja con confeti $\rightarrow$ y a los 3 días te desbloquea la función social.
* **Life360 (Competidor Directo #1):**
  * **Minuto 0:** Solo confirma que la persona está vinculada con un pin en el mapa.
  * **Día 1:** Sugiere ponerle nombre al lugar donde está ("¿Esto es Casa? Creá tu lugar seguro").
  * **Día 2:** Al detectar un viaje en auto, muestra la velocidad: *"Lucas viajó a 65 km/h. Activá el reporte de manejo"*.
* **Blinkist (Inventores del modelo de Timeline transparente):**
  * Durante el onboarding no te venden el catálogo entero. Te dan 1 libro que te interesa. Cuando ya leíste el primer capítulo, te ofrecen el plan anual.

---

## 3. La Estrategia Estoy Ok: "El Camino del Escudo" (Drip Feature Activation)

En Estoy Ok tenemos **mucho más valor que un simple WhatsApp**:
* Botón de Bienestar Diario (Check-in con neón).
* Núcleos familiares interactivos.
* Zonas Seguras con alertas perimetrales automáticas de entrada/salida.
* Telemetría vehicular (velocidad en vivo, aceleraciones bruscas y Fuerza G).
* Historial de rutas calle por calle.

**La Regla de Oro:** **NO entregues todo el banquete en el primer bocado. Serví un plato cada 24 horas.**  
Al dosificar una función nueva cada día, logramos que el usuario abra la app todos los días durante sus 7 días de regalo. Al día 7, la app ya es parte indispensable de su rutina familiar.

---

## 4. El Embudo de 7 Días Dosificado (Cronograma Día por Día)

```mermaid
flowchart TD
    D0["Día 0: El Contacto y el Alivio<br/>(WhatsApp enviado + 7 Días Gratis sin tarjeta)"] --> D1["Día 1: El Hábito del Bienestar<br/>(1 toque: Botón Estoy OK)"]
    D1 --> D2["Día 2: El Lugar Seguro<br/>(Crear Zona Casa en Mapa)"]
    D2 --> D3["Día 3: El Segundo Familiar<br/>(Contacto de Respaldo)"]
    D3 --> D4["Día 4: Protección Vehicular<br/>(Límite de velocidad y scoring)"]
    D4 --> D5["Día 5: Aviso Amigable de Cierre<br/>(Faltan 48 hs de regalo)"]
    D5 --> D7["Día 7: Conversión Natural en Google Play<br/>(Asegurar el Escudo Activo)"]
```

### Detalle por Día:

* **Día 0 (Inmediato - Onboarding): LA CELEBRACIÓN LIMPIA**
  * Pantalla sin precios, sin planes, sin scroll.
  * Título: *"¡[Familiar] ya está en tu red!"*
  * Mensaje: *"Le avisamos por WhatsApp que lo agregaste. Tenés 7 Días de Cobertura Total Gratis sin tarjeta."*
  * Botón único: **[ Ir a mi Panel ]**.

* **Día 1 (A las 12-24 hs): EL HÁBITO DEL BIENESTAR**
  * **Notificación Push:** *"👋 [Nombre], [Familiar] ya está esperando tu reporte. Tocá 'Estoy OK' hoy para probar tu escudo diario."*
  * **En la App:** La tarjeta `SecurityChecklistCard` destaca la misión 1: *"Tocá 1 vez al día el botón verde"*.

* **Día 2 (A las 48 hs): LA ZONA SEGURA (CASA)**
  * **Notificación Push:** *"📍 ¿Y si [Familiar] llega tarde? Creá la Zona Segura 'Casa' en el mapa para que Estoy Ok te avise cuando llegue sin que tenga que escribirte."*
  * **En la App:** Navegación guiada con 1 toque al mapa con el radio de 150m preconfigurado.

* **Día 3 (A las 72 hs): EL CONTACTO DE RESPALDO (EFECTO MULTI-CONTACTO)**
  * **Notificación Push:** *"🛡️ ¿Y si [Familiar 1] no puede atender el celular? Sumá un segundo contacto de respaldo (Hijo/a, Hermano/a o Pareja)."*
  * **En la App:** Chip interactivo visible: *"➕ Sumar contacto de respaldo"*.

* **Día 4 (A las 96 hs): PROTECCIÓN VEHICULAR Y VELOCIDAD**
  * **Notificación Push:** *"🚗 Monitoreo en ruta: Estoy Ok cuida a tu familia en movimiento con alertas de velocidad y detección de impacto por Fuerza G."*
  * **En la App:** En la pestaña Vehículo, exhibición interactiva del velocímetro y scoring.

* **Día 5 (A las 120 hs): LA LÍNEA DE TIEMPO TRANSPARENTE (PRE-PAYWALL)**
  * **Notificación Push:** *"⏳ Tu prueba de regalo termina en 48 hs. Tu familia ya tiene 1 zona segura y alertas activas."*
  * **En la App:** Al abrir la app, ahora sí aparece el diálogo con los precios de Google Play ($4.99 / $2.99) y la opción de asegurar la suscripción antes de que se interrumpa el servicio.

* **Día 7: EL CIERRE NATURAL**
  * Vence el reverse trial en backend (`ExpireTrials.php`).
  * Mensaje al abrir la app: *"Tu prueba gratuita ha finalizado. Para mantener protegidos a [Familiar 1] y [Familiar 2], elegí tu plan en Google Play."*

---

## 5. Recomendación Estratégica: ¿Hacerlo ahora o en la próxima versión?

### Diagnóstico de Madurez:
1. **Lo que YA tenemos funcionando hoy (v1.1.5 en tu celular):**
   * El Reverse Trial en el backend ya funciona (asigna 7 días sin tarjeta).
   * La expiración limpia a los 7 días ya está programada.
   * La app ya no bloquea con tarjeta obligatoria.
2. **El problema puntual que detectaste hoy:**
   * La pantalla modal [`imagen3011.jpg`](file:///home/nicolas/aplicaciones/estoyok/docs/imagen3011.jpg) quedó visualmente "sobrecargada" porque mantuvimos los selectores de precios y la línea de tiempo vieja encima del nuevo mensaje de regalo.

### Veredicto y Hoja de Ruta:
**No conviene mezclar todo de golpe en un cambio gigante.** La mejor práctica de ingeniería y producto es dividirlo en 2 pasos controlados:

* **Paso 1 (Inmediato - Ajuste Fino de v1.1.5):**
  * **Limpiar el modal `WelcomeSoftPaywallDialog.kt`:** Quitarle los selectores de precios en dólares ($4.99 / $2.99) y la caja de 3 pasos de Google Play. Dejarlo como un modal de bienvenida 100% limpio, de media pantalla, sin scroll, enfocado en el éxito de haber agregado al familiar y el regalo de los 7 días.
  * Esto te deja una versión 1.1.5 impecable para lanzar a Google Play esta misma semana.

* **Paso 2 (Próxima Versión - v1.1.6):**
  * Implementar el sistema completo de **Push Drip diario (Día 1 Bienestar $\rightarrow$ Día 2 Zona Segura $\rightarrow$ Día 3 Contacto Respaldo $\rightarrow$ Día 4 Conducción)** en el backend y los banners progresivos.

---

## 6. Boceto de Diseño para el Modal Limpio de v1.1.5

```text
┌────────────────────────────────────────────────────────┐
│ [🛡️ REGALO DE BIENVENIDA · 7 DÍAS GRATIS]           [✕] │
│                                                        │
│             ¡Nicolás ya está en tu red!                │
│                                                        │
│  ┌──────────────────────────────────────────────────┐  │
│  │ 💬 Le enviamos un WhatsApp oficial a Nicolás      │  │
│  │    avisándole que lo agregaste como seguridad.   │  │
│  └──────────────────────────────────────────────────┘  │
│                                                        │
│  ┌──────────────────────────────────────────────────┐  │
│  │ 🎉 ¡Tu Escudo Premium de 7 Días ya está activo!  │  │
│  │    WhatsApp automático, SOS de bolsillo y         │  │
│  │    detección de choques. 100% sin tarjeta.        │  │
│  └──────────────────────────────────────────────────┘  │
│                                                        │
│        [ ¡Empezar a Cuidar a mi Familia! 🛡️ ]          │
│                                                        │
└────────────────────────────────────────────────────────┘
```
*(Altura total: ~380 dp. Entra perfectamente en cualquier pantalla sin necesidad de scroll).*

---

## 7. Requisitos Críticos para v1.1.6 (Hallazgos de Producción 12/12/2026)

1. **Pre-permiso de Notificaciones Push (`POST_NOTIFICATIONS`) en Día 0:**
   * **Problema detectado:** Actualmente `POST_NOTIFICATIONS` solo se solicita al entrar a `MapaScreen.kt` o tocar el switch en `AjustesScreen.kt`. Si un usuario nunca entra al Mapa, la app nunca le pide permiso para recibir notificaciones push.
   * **Solución:** Mostrar un diálogo de **pre-permiso propio** justo al guardar el primer contacto (o al entrar a `PanelScreen` por primera vez): *"Activa las notificaciones para enterarte al instante si [Nombre] llega a una zona segura o si tu escudo está por vencer."*
   * Solo si toca **"Sí, activar avisos"** se dispara el popup nativo de Android (evitando quemar los 2 intentos del sistema). Si toca **"Ahora no"**, se puede volver a ofrecer desde `PanelScreen`.

2. **Cascada Multi-Canal (Push $\rightarrow$ Email):**
   * Si un usuario no tiene `fcm_token` activo o no completó la acción tras el Push, el backend (`SendActivationNudges`) dispara automáticamente un **Email vía Resend** para los hitos clave (Día 2 Zona Segura, Día 5 aviso de 48 hs y Día 7 vencimiento), con Deep Link directo a la acción.

3. **Paywall de Rescate Post-Expiración:**
   * Al vencer el `free_reverse_trial` (Día 7, `subscription_status = 'canceled'`), mostrar al abrir la app o hacer check-in un diálogo claro informando que las alertas automáticas por WhatsApp al familiar quedaron pausadas, con CTA directo a Google Play Billing.

4. **Telemetría de Push y Aperturas (`fcm_tokens_count` + `app_opens` / `last_seen_at`):**
   * Exponer `fcm_tokens_count` (dispositivos con token FCM activo) y registrar aperturas de la app (`app_opens` / `last_seen_at`) en `/api/maintenance/users-activity` para medir con precisión la tasa real de aceptación de Push y la retención del Drip de 7 días.

package com.estoyok.app.features.tracking.presentation

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.estoyok.app.core.theme.*

@Composable
fun WelcomeSoftPaywallDialog(
    onDismiss: () -> Unit,
    contactName: String? = null,
    viewModel: FamiliaViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var selectedPlan by remember { mutableStateOf("monthly") } // "monthly" vs "annual"
    val hasUsedTrial = viewModel.user?.hasUsedTrial == true

    BackHandler {
        onDismiss()
    }

    Dialog(
        onDismissRequest = { onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.85f))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = DarkBackground),
                border = BorderStroke(1.5.dp, PrimaryEmerald.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header con badge estilizado y botón de cierre
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = PrimaryEmerald.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "🛡️ REGALO DE BIENVENIDA · 7 DÍAS GRATIS",
                                color = PrimaryEmerald,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        IconButton(
                            onClick = { onDismiss() },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar",
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (!contactName.isNullOrBlank()) "¡$contactName ya está en tu red!" else "¡Te damos la bienvenida a Estoy Ok!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    if (!contactName.isNullOrBlank()) {
                        Surface(
                            color = PrimaryEmerald.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PrimaryEmerald.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("💬 ", fontSize = 16.sp)
                                Text(
                                    text = "Le acabamos de enviar un WhatsApp oficial a $contactName avisándole que lo agregaste como tu contacto de seguridad.",
                                    fontSize = 11.5.sp,
                                    color = PrimaryEmerald,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 15.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Surface(
                        color = GoldAccent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🎉 ", fontSize = 16.sp)
                            Text(
                                text = "¡Tu Escudo Premium de 7 Días ya está activo! Sin tarjeta de crédito.",
                                fontSize = 11.5.sp,
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (!contactName.isNullOrBlank()) 
                            "Disfrutás de WhatsApp oficial, SOS de bolsillo y detección de choques para cuidar a $contactName sin pagar nada hoy." 
                        else 
                            "Disfrutás de 7 días de protección completa para vos y tu familia sin tarjeta de crédito.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Beneficios clave en tarjeta compacta
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            BenefitRowItem(
                                iconText = "🚨",
                                title = "SOS por WhatsApp",
                                description = "Audio de 15s y ubicación GPS en tiempo real."
                            )
                            BenefitRowItem(
                                iconText = "⚠️",
                                title = "Aviso de Bienestar",
                                description = "Alerta con mapa si no confirmás tu reporte."
                            )
                            BenefitRowItem(
                                iconText = "💥",
                                title = "Detección de Choque",
                                description = "Alerta automática por impactos de Fuerza G."
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Línea de Tiempo Visual: "Prueba sin Riesgo de Google Play" compacta
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DarkBackground),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PrimaryEmerald.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "TU PRUEBA SIN RIESGO EN 3 PASOS:",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryEmerald
                            )

                            TrialTimelineRow(
                                stepEmoji = "🟢",
                                dayText = "Hoy:",
                                descText = "Acceso total Premium por $0.00."
                            )
                            TrialTimelineRow(
                                stepEmoji = "🔔",
                                dayText = "Día 5:",
                                descText = "Notificación de aviso antes de que termine."
                            )
                            TrialTimelineRow(
                                stepEmoji = "🛡️",
                                dayText = "Día 7:",
                                descText = "Comienza tu plan o cancelás antes en Play Store en 1 toque."
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Selector de Plan: Mensual vs Anual
                    Text(
                        text = "Elegí tu modalidad post-prueba:",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlanSelectCard(
                            title = "Anual (Ahorra 40%)",
                            price = "$2.99 / mes",
                            subtitle = "7 días gratis, luego $35.99/año",
                            isSelected = selectedPlan == "annual",
                            badge = "MEJOR VALOR 🔥",
                            onClick = { selectedPlan = "annual" },
                            modifier = Modifier.weight(1f)
                        )
                        PlanSelectCard(
                            title = "Mensual",
                            price = "$4.99 / mes",
                            subtitle = "7 días gratis, luego mensual",
                            isSelected = selectedPlan == "monthly",
                            badge = null,
                            onClick = { selectedPlan = "monthly" },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Botón Principal: Entendido y Empezar a Proteger
                    Button(
                        onClick = {
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        contentPadding = PaddingValues(vertical = 6.dp, horizontal = 12.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryEmerald,
                            contentColor = TextOnPrimary
                        )
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "¡Empezar mi Prueba de 7 Días! 🛡️",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextOnPrimary,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Sin tarjeta de crédito • 100% Bonificado",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextOnPrimary.copy(alpha = 0.9f),
                                lineHeight = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Opción Secundaria para suscribirse de forma opcional por adelantado
                    TextButton(
                        onClick = {
                            val activity = context as? Activity
                            if (activity != null && viewModel.isGooglePlayBillingReady) {
                                viewModel.launchGooglePlaySubscription(activity, selectedPlan, hasUsedTrial) { msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                                onDismiss()
                            } else {
                                onDismiss()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Asegurar mi suscripción en Google Play 👑",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = GoldPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrialTimelineRow(
    stepEmoji: String,
    dayText: String,
    descText: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = stepEmoji, fontSize = 12.sp)
        Text(
            text = dayText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = descText,
            fontSize = 10.5.sp,
            color = TextSecondary,
            lineHeight = 14.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun BenefitRowItem(
    iconText: String,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = iconText, fontSize = 14.sp)
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = description,
                fontSize = 10.5.sp,
                color = TextSecondary,
                lineHeight = 13.5.sp
            )
        }
    }
}

@Composable
private fun PlanSelectCard(
    title: String,
    price: String,
    subtitle: String,
    isSelected: Boolean,
    badge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .border(
                BorderStroke(
                    if (isSelected) 2.dp else 1.dp,
                    if (isSelected) PrimaryEmerald else BorderColor
                ),
                RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) PrimaryEmerald.copy(alpha = 0.12f) else CardBackground
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (badge != null) {
                Surface(
                    color = PrimaryEmerald,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = badge,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextOnPrimary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.5.dp)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
            } else {
                Spacer(modifier = Modifier.height(13.dp))
            }

            Text(
                text = title,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) PrimaryEmerald else TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(1.dp))

            Text(
                text = price,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(1.dp))

            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = TextMuted,
                textAlign = TextAlign.Center,
                lineHeight = 11.sp
            )
        }
    }
}

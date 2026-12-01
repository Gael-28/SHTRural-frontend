package com.example.sht_rural

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sht_rural.ui.theme.AzulMedico
import com.example.sht_rural.ui.theme.AzulMedicoClaro
import com.example.sht_rural.ui.theme.GrisBorde
import com.example.sht_rural.ui.theme.GrisFondo
import com.example.sht_rural.ui.theme.TextoPrincipal
import com.example.sht_rural.ui.theme.TextoSecundario

@Composable
fun BienvenidaScreen(
    onIniciarSesionClick: () -> Unit,
    onAgendarConsultaGratisClick: () -> Unit,
    onAccesoPersonalClick: () -> Unit = {},
) {
    val scrollState = rememberScrollState()
    val tieneConexion = rememberTieneConexion()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisFondo)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Encabezado superior: título a la izquierda y badge de conexión a la derecha
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SHT-Rural",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
                Text(
                    text = "Salud rural",
                    fontSize = 13.sp,
                    color = TextoSecundario
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            BadgeEstadoConexion(tieneConexion = tieneConexion)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Tarjeta principal de bienvenida y acciones
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, GrisBorde)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Bienvenido a tu centro de salud rural",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Atención médica cerca de tu comunidad, incluso sin conexión.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = TextoSecundario
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Botón principal: Agendar Consulta Gratis
                Button(
                    onClick = onAgendarConsultaGratisClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AzulMedico,
                        contentColor = Color.White
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Agendar Consulta Gratis",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Botón secundario: Iniciar sesión
                OutlinedButton(
                    onClick = onIniciarSesionClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, AzulMedico),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = AzulMedico
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Iniciar sesión",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lista de características en la parte inferior
        TarjetaCaracteristica(
            icono = Icons.Outlined.MedicalServices,
            titulo = "Teleconsultas y pre-diagnósticos",
            descripcion = "Registra tus síntomas y recibe orientación médica rápida."
        )

        Spacer(modifier = Modifier.height(12.dp))

        TarjetaCaracteristica(
            icono = Icons.Outlined.CloudOff,
            titulo = "Funciona sin internet",
            descripcion = "Tu información se guarda en el teléfono y se sincroniza después."
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = AzulMedico,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Tus datos están protegidos",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
                Text(
                    text = "Se guardan de forma segura en este dispositivo.",
                    fontSize = 12.sp,
                    color = TextoSecundario
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = onAccesoPersonalClick) {
            Text(
                text = "¿Eres personal médico? Ingresar aquí",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = AzulMedico
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun BadgeEstadoConexion(tieneConexion: Boolean) {
    val colorFondo = if (tieneConexion) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
    val colorBorde = if (tieneConexion) Color(0xFFA5D6A7) else Color(0xFFFFCC80)
    val colorIndicador = if (tieneConexion) Color(0xFF2E7D32) else Color(0xFFEF6C00)
    val colorTexto = if (tieneConexion) Color(0xFF1B5E20) else Color(0xFFE65100)

    Surface(
        shape = RoundedCornerShape(50),
        color = colorFondo,
        border = BorderStroke(1.dp, colorBorde)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colorIndicador)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (tieneConexion) "Modo con conexión" else "Modo sin conexión",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorTexto
            )
        }
    }
}

@Composable
private fun TarjetaCaracteristica(
    icono: ImageVector,
    titulo: String,
    descripcion: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, GrisBorde)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(10.dp),
                color = AzulMedicoClaro
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icono,
                        contentDescription = null,
                        tint = AzulMedico,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = titulo,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = descripcion,
                    fontSize = 13.sp,
                    color = TextoSecundario
                )
            }
        }
    }
}

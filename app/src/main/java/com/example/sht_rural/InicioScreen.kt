package com.example.sht_rural

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sht_rural.ui.theme.*

@Composable
fun InicioScreen(
    nombrePromotora: String = "MARÍA",
    pendientesPorEnviar: Int = 3,
    totalExpedientesLocales: Int = 12,
    onNuevaConsultaClick: () -> Unit,
    onExpedientesLocalesClick: () -> Unit,
    onCerrarSesionClick: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    var mostrarMenuPerfil by remember { mutableStateOf(false) }
    val tieneConexion = rememberTieneConexion()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisFondo)
            .statusBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // 1. Encabezado superior (Saludo + subtítulo de expedientes locales + Perfil)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hola, $nombrePromotora",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "SHT-Rural · $totalExpedientesLocales expedientes locales",
                    fontSize = 13.sp,
                    color = TextoSecundario
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Botón de perfil (mínimo 48dp de área táctil)
            Box {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { mostrarMenuPerfil = true },
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, GrisBorde)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "Perfil de usuario",
                            tint = TextoPrincipal
                        )
                    }
                }

                DropdownMenu(
                    expanded = mostrarMenuPerfil,
                    onDismissRequest = { mostrarMenuPerfil = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Paciente: $nombrePromotora", fontWeight = FontWeight.SemiBold) },
                        onClick = { mostrarMenuPerfil = false },
                        enabled = false
                    )
                    DropdownMenuItem(
                        text = { Text("Cerrar sesión") },
                        onClick = {
                            mostrarMenuPerfil = false
                            onCerrarSesionClick()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Banner persistente de Estado Offline-First conectado en tiempo real
        BannerEstadoConexion(
            estaConectado = tieneConexion,
            pendientesPorEnviar = pendientesPorEnviar
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 3. Título de sección
        Text(
            text = "¿Qué deseas hacer?",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextoPrincipal
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Tu trabajo se guardará aunque no haya señal.",
            fontSize = 14.sp,
            color = TextoSecundario
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Tarjeta destacada: Registros por enviar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 76.dp)
                .clickable { onExpedientesLocalesClick() },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = AzulMedicoClaro),
            border = BorderStroke(1.5.dp, AzulMedico)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AzulMedico),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CloudUpload,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "REGISTROS POR ENVIAR",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )
                    Text(
                        text = "$pendientesPorEnviar pendientes",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulMedico
                    )
                    Text(
                        text = if (tieneConexion) {
                            "Listos para sincronizar"
                        } else {
                            "Se enviarán al recuperar señal"
                        },
                        fontSize = 12.sp,
                        color = TextoSecundario
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Ver pendientes",
                    tint = TextoPrincipal
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 5. Opciones principales del menú (solo Nueva consulta y Expedientes locales)
        TarjetaAccionMenu(
            titulo = "Nueva consulta",
            subtitulo = "Registro y pre-diagnóstico",
            icono = Icons.Outlined.Add,
            esAccionPrincipal = true,
            onClick = onNuevaConsultaClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        TarjetaAccionMenu(
            titulo = "Expedientes locales",
            subtitulo = "$totalExpedientesLocales guardados en el dispositivo",
            icono = Icons.Outlined.Description,
            onClick = onExpedientesLocalesClick
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 6. Pie de respaldo local
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = TextoSecundario,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Respaldo local activo en este dispositivo",
                fontSize = 12.sp,
                color = TextoSecundario
            )
        }
    }
}

@Composable
fun BannerEstadoConexion(
    estaConectado: Boolean,
    pendientesPorEnviar: Int? = null
) {
    val subtitulo = when {
        estaConectado && pendientesPorEnviar != null && pendientesPorEnviar > 0 ->
            "Sincronización disponible · $pendientesPorEnviar pendientes"
        estaConectado && pendientesPorEnviar != null ->
            "Sincronización disponible"
        estaConectado ->
            "Listo para sincronizar"
        !estaConectado && pendientesPorEnviar != null && pendientesPorEnviar > 0 ->
            "Se guarda en el teléfono · $pendientesPorEnviar pendientes"
        !estaConectado && pendientesPorEnviar != null ->
            "Se guarda en el teléfono"
        else ->
            "Datos guardados en este dispositivo"
    }

    val colorFondo = if (estaConectado) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
    val colorBorde = if (estaConectado) Color(0xFFA5D6A7) else Color(0xFFFFCC80)
    val colorIndicador = if (estaConectado) Color(0xFF2E7D32) else Color(0xFFEF6C00)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colorFondo,
        border = BorderStroke(1.dp, colorBorde)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (estaConectado) Icons.Outlined.Wifi else Icons.Outlined.SignalCellularOff,
                    contentDescription = null,
                    tint = colorIndicador,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (estaConectado) "Modo con conexión" else "Modo sin conexión",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
                Text(
                    text = subtitulo,
                    fontSize = 12.sp,
                    color = TextoSecundario
                )
            }
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(colorIndicador)
            )
        }
    }
}

@Composable
fun TarjetaAccionMenu(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    esAccionPrincipal: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 72.dp) // Área táctil amplia para accesibilidad
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            width = if (esAccionPrincipal) 1.5.dp else 1.dp,
            color = if (esAccionPrincipal) AzulMedico else GrisBorde
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (esAccionPrincipal) AzulMedico else GrisFondo),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = if (esAccionPrincipal) Color.White else TextoPrincipal
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
                Text(
                    text = subtitulo,
                    fontSize = 13.sp,
                    color = TextoSecundario
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextoSecundario
            )
        }
    }
}

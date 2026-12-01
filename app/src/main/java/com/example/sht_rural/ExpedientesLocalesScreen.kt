package com.example.sht_rural

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sht_rural.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ExpedientesLocalesScreen(
    expedientes: List<Expediente>,
    onVolverClick: () -> Unit,
    onSincronizarAhoraClick: () -> Unit = {}
) {
    var filtroSeleccionado by remember { mutableStateOf("Todos") }

    val expedientesFiltrados = when (filtroSeleccionado) {
        "Por enviar" -> expedientes.filter { !it.sincronizado }
        "Sincronizados" -> expedientes.filter { it.sincronizado }
        else -> expedientes
    }

    val pendientesCount = expedientes.count { !it.sincronizado }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisFondo)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Barra superior
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onVolverClick() },
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, GrisBorde)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar",
                            tint = TextoPrincipal
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "SHT-Rural", fontSize = 12.sp, color = TextoSecundario)
                    Text(
                        text = "Expedientes locales",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )
                }
            }

            // Botón manual de sincronización (útil para pruebas)
            if (pendientesCount > 0) {
                FilledTonalButton(
                    onClick = onSincronizarAhoraClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = AzulMedicoClaro,
                        contentColor = AzulMedico
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Sync,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Enviar ($pendientesCount)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Banner de estado de conexión en tiempo real
        BannerEstadoConexion(estaConectado = rememberTieneConexion())

        Spacer(modifier = Modifier.height(16.dp))

        // Filtros rápidos (Todos / Por enviar / Sincronizados)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Todos", "Por enviar", "Sincronizados").forEach { filtro ->
                val activo = filtro == filtroSeleccionado
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clickable { filtroSeleccionado = filtro },
                    shape = RoundedCornerShape(10.dp),
                    color = if (activo) AzulMedico else Color.White,
                    border = BorderStroke(1.dp, if (activo) AzulMedico else GrisBorde)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = filtro,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (activo) Color.White else TextoSecundario
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lista de expedientes
        if (expedientesFiltrados.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.FolderOpen,
                        contentDescription = null,
                        tint = TextoSecundario,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No hay expedientes en esta vista",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextoPrincipal
                    )
                    Text(
                        text = "Los registros guardados aparecerán aquí.",
                        fontSize = 13.sp,
                        color = TextoSecundario
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(expedientesFiltrados) { expediente ->
                    TarjetaExpedienteItem(expediente)
                }
            }
        }
    }
}

@Composable
fun TarjetaExpedienteItem(expediente: Expediente) {
    val formatoHora = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val fechaTexto = formatoHora.format(Date(expediente.fechaRegistro))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, GrisBorde)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = expediente.nombrePaciente,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal,
                    modifier = Modifier.weight(1f)
                )

                // Etiqueta de estado (Por enviar vs Sincronizado)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (expediente.sincronizado) Color(0xFFE8F5E9) else AzulMedicoClaro
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (expediente.sincronizado) Icons.Outlined.CloudDone else Icons.Outlined.CloudUpload,
                            contentDescription = null,
                            tint = if (expediente.sincronizado) Color(0xFF2E7D32) else AzulMedico,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (expediente.sincronizado) "Sincronizado" else "Por enviar",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (expediente.sincronizado) Color(0xFF2E7D32) else AzulMedico
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${expediente.edad.ifBlank { "--" }} años · ${expediente.comunidad.ifBlank { "Sin comunidad" }}",
                fontSize = 13.sp,
                color = TextoSecundario
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = GrisBorde)
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Síntomas: ${expediente.sintomas.ifBlank { "Ninguno registrado" }}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextoPrincipal
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Cita: ${expediente.fechaCita} (${expediente.horaCita})",
                    fontSize = 12.sp,
                    color = TextoSecundario
                )
                Text(
                    text = fechaTexto,
                    fontSize = 11.sp,
                    color = TextoSecundario
                )
            }
        }
    }
}

package com.example.sht_rural

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sht_rural.ui.theme.*

@Composable
fun NuevaConsultaScreen(
    onVolverClick: () -> Unit,
    onGuardarExpediente: (Expediente) -> Unit
) {
    var pasoActual by remember { mutableIntStateOf(1) }

    // Estados del Paso 1
    var nombreCompleto by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }
    var comunidad by remember { mutableStateOf("") }
    var diaSeleccionado by remember { mutableStateOf("Mié. 18 marzo") }
    var horaSeleccionada by remember { mutableStateOf("11:30") }

    // Estados del Paso 2
    val sintomasSeleccionados = remember { mutableStateListOf<String>() }
    var notas by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisFondo)
            .statusBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Barra superior con botón atrás
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable {
                            if (pasoActual > 1) pasoActual-- else onVolverClick()
                        },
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
                        text = when (pasoActual) {
                            1 -> "Nuevo paciente"
                            2 -> "Registro de consulta"
                            else -> "Revisar y guardar"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Indicador de progreso (Paso X de 3)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Paso $pasoActual de 3",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )
            Text(
                text = when (pasoActual) {
                    1 -> "Datos y cita"
                    2 -> "Síntomas"
                    else -> "Revisión"
                },
                fontSize = 13.sp,
                color = TextoSecundario
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { pasoActual / 3f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = AzulMedico,
            trackColor = GrisBorde,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Banner de estado de conexión en tiempo real
        BannerEstadoConexion(estaConectado = rememberTieneConexion())

        Spacer(modifier = Modifier.height(20.dp))

        // Contenido dinámico según el paso
        when (pasoActual) {
            1 -> {
                Text("Datos del paciente", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                Text("Completa la información básica.", fontSize = 14.sp, color = TextoSecundario)
                Spacer(modifier = Modifier.height(16.dp))

                Text("Nombre completo", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextoPrincipal)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = nombreCompleto,
                    onValueChange = { nombreCompleto = it },
                    placeholder = { Text("Ej. Juana Hernández") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(0.35f)) {
                        Text("Edad", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextoPrincipal)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = edad,
                            onValueChange = { edad = it },
                            placeholder = { Text("Años") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            )
                        )
                    }
                    Column(modifier = Modifier.weight(0.65f)) {
                        Text("Comunidad", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextoPrincipal)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = comunidad,
                            onValueChange = { comunidad = it },
                            placeholder = { Text("Ej. Tlanchinol") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Selector rápido de cita
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, GrisBorde)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Programar cita", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                        Text("Selecciona horario disponible", fontSize = 13.sp, color = TextoSecundario)
                        Spacer(modifier = Modifier.height(12.dp))

                        val horarios = listOf("09:00", "11:30", "13:00")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            horarios.forEach { hora ->
                                val activo = hora == horaSeleccionada
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clickable { horaSeleccionada = hora },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (activo) AzulMedico else GrisFondo,
                                    border = BorderStroke(1.dp, if (activo) AzulMedico else GrisBorde)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = hora,
                                            color = if (activo) Color.White else TextoPrincipal,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { if (nombreCompleto.isNotBlank()) pasoActual = 2 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulMedico)
                ) {
                    Text("Continuar a síntomas", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }

            2 -> {
                Text("Registro de síntomas", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                Text("Selecciona uno o varios síntomas.", fontSize = 14.sp, color = TextoSecundario)
                Spacer(modifier = Modifier.height(16.dp))

                // Cuadrícula 2x2 de tarjetas grandes
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TarjetaSintoma(
                        titulo = "Fiebre",
                        subtitulo = "Temperatura alta",
                        icono = Icons.Outlined.Thermostat,
                        seleccionado = sintomasSeleccionados.contains("Fiebre"),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (sintomasSeleccionados.contains("Fiebre")) sintomasSeleccionados.remove("Fiebre")
                            else sintomasSeleccionados.add("Fiebre")
                        }
                    )
                    TarjetaSintoma(
                        titulo = "Dolor",
                        subtitulo = "¿Dónde le duele?",
                        icono = Icons.Outlined.AddCircleOutline,
                        seleccionado = sintomasSeleccionados.contains("Dolor"),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (sintomasSeleccionados.contains("Dolor")) sintomasSeleccionados.remove("Dolor")
                            else sintomasSeleccionados.add("Dolor")
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TarjetaSintoma(
                        titulo = "Tos",
                        subtitulo = "Seca o con flema",
                        icono = Icons.Outlined.Air,
                        seleccionado = sintomasSeleccionados.contains("Tos"),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (sintomasSeleccionados.contains("Tos")) sintomasSeleccionados.remove("Tos")
                            else sintomasSeleccionados.add("Tos")
                        }
                    )
                    TarjetaSintoma(
                        titulo = "Lesión",
                        subtitulo = "Herida o irritación",
                        icono = Icons.Outlined.Healing,
                        seleccionado = sintomasSeleccionados.contains("Lesión"),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (sintomasSeleccionados.contains("Lesión")) sintomasSeleccionados.remove("Lesión")
                            else sintomasSeleccionados.add("Lesión")
                        }
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text("Notas y observaciones", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextoPrincipal)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = notas,
                    onValueChange = { notas = it },
                    placeholder = { Text("Describe cuándo comenzó, intensidad u otros datos...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { pasoActual = 3 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulMedico)
                ) {
                    Text("Revisar expediente", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }

            3 -> {
                Text("Resumen del expediente", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                Text("Revisa los datos antes de guardar.", fontSize = 14.sp, color = TextoSecundario)
                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, GrisBorde)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("PACIENTE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextoSecundario)
                        Text(nombreCompleto.ifBlank { "Sin nombre" }, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                        Text("${edad.ifBlank { "--" }} años · ${comunidad.ifBlank { "Comunidad" }}", fontSize = 14.sp, color = TextoSecundario)
                        HorizontalDivider(color = GrisBorde)
                        Text("Cita médica: $diaSeleccionado · $horaSeleccionada", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextoPrincipal)
                        Text(
                            text = "Síntomas: ${if (sintomasSeleccionados.isEmpty()) "Ninguno especificado" else sintomasSeleccionados.joinToString(" · ")}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextoPrincipal
                        )
                        if (notas.isNotBlank()) {
                            Text("Notas: \"$notas\"", fontSize = 14.sp, color = TextoSecundario)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Aviso de guardado local Offline-First
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = AzulMedicoClaro),
                    border = BorderStroke(1.5.dp, AzulMedico)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(AzulMedico),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.CloudUpload, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Se guardará en este dispositivo", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AzulMedico)
                            Text("Se enviará automáticamente cuando el sistema detecte señal celular o satelital.", fontSize = 12.sp, color = TextoSecundario)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val nuevoExpediente = Expediente(
                            nombrePaciente = nombreCompleto,
                            edad = edad,
                            comunidad = comunidad,
                            fechaCita = diaSeleccionado,
                            horaCita = horaSeleccionada,
                            sintomas = sintomasSeleccionados.joinToString(" · "),
                            notas = notas,
                            sincronizado = false
                        )
                        onGuardarExpediente(nuevoExpediente)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulMedico)
                ) {
                    Icon(Icons.Outlined.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Confirmar y guardar localmente", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TarjetaSintoma(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    seleccionado: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(120.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionado) AzulMedicoClaro else Color.White
        ),
        border = BorderStroke(
            width = if (seleccionado) 2.dp else 1.dp,
            color = if (seleccionado) AzulMedico else GrisBorde
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (seleccionado) AzulMedico else GrisFondo),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = if (seleccionado) Color.White else TextoPrincipal
                )
            }
            Column {
                Text(titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                Text(subtitulo, fontSize = 12.sp, color = TextoSecundario)
            }
        }
    }
}
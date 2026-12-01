package com.example.sht_rural

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sht_rural.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AccesoPersonalScreen(
    onVolverClick: () -> Unit
) {
    var autenticado by remember { mutableStateOf(false) }
    var pinIngresado by remember { mutableStateOf("") }
    var errorPin by remember { mutableStateOf(false) }

    var expedientesNube by remember { mutableStateOf<List<Expediente>>(emptyList()) }
    var cargando by remember { mutableStateOf(false) }
    var errorConexion by remember { mutableStateOf(false) }
    var busqueda by remember { mutableStateOf("") }
    var expedienteSeleccionado by remember { mutableStateOf<Expediente?>(null) }

    val tieneConexion = rememberTieneConexion()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    fun cargarDatos() {
        scope.launch {
            if (!tieneConexion) {
                errorConexion = true
                cargando = false
                return@launch
            }
            cargando = true
            errorConexion = false
            val resultado = ApiClient.obtenerExpedientesNube()
            expedientesNube = resultado
            cargando = false
        }
    }

    fun validarPin() {
        focusManager.clearFocus()
        if (pinIngresado.trim() == "1234") {
            errorPin = false
            autenticado = true
        } else {
            errorPin = true
        }
    }

    LaunchedEffect(autenticado) {
        if (autenticado) {
            cargarDatos()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisFondo)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        if (!autenticado) {
            // Encabezado de acceso médico
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                            contentDescription = "Volver a bienvenida",
                            tint = TextoPrincipal
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "SHT-Rural · Personal médico",
                        fontSize = 12.sp,
                        color = TextoSecundario
                    )
                    Text(
                        text = "Acceso de personal",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            BannerEstadoConexion(estaConectado = tieneConexion)

            Spacer(modifier = Modifier.height(20.dp))

            // Tarjeta de acceso rápido con PIN médico
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, GrisBorde)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = AzulMedicoClaro
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.AdminPanelSettings,
                                contentDescription = null,
                                tint = AzulMedico,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Identificación médica",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ingresa la clave institucional para consultar los expedientes en la nube.",
                        fontSize = 13.sp,
                        color = TextoSecundario,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = pinIngresado,
                        onValueChange = { nuevo ->
                            pinIngresado = nuevo.filter { it.isDigit() }.take(8)
                            errorPin = false
                        },
                        label = { Text("PIN médico (Demo: 1234)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.NumberPassword,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { validarPin() }
                        ),
                        isError = errorPin,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AzulMedico,
                            unfocusedBorderColor = GrisBorde,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )

                    if (errorPin) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "PIN incorrecto. Verifica e intenta de nuevo.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { validarPin() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AzulMedico)
                    ) {
                        Text("Ingresar", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onVolverClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GrisBorde),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextoPrincipal)
                    ) {
                        Text("Volver a bienvenida", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            // Encabezado del Panel Médico
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Panel Médico",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )
                    Text(
                        text = "${expedientesNube.size} expedientes cargados de la nube",
                        fontSize = 13.sp,
                        color = TextoSecundario
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = { cargarDatos() },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = AzulMedicoClaro,
                            contentColor = AzulMedico
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Actualizar",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Actualizar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            autenticado = false
                            pinIngresado = ""
                            onVolverClick()
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        border = BorderStroke(1.dp, GrisBorde),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = TextoPrincipal
                        )
                    ) {
                        Text("Salir", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Indicador de estado de conexión en tiempo real
            BannerEstadoConexion(estaConectado = tieneConexion)

            Spacer(modifier = Modifier.height(14.dp))

            // Barra de búsqueda
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                placeholder = { Text("Buscar por paciente o comunidad...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (busqueda.isNotEmpty()) {
                        IconButton(onClick = { busqueda = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AzulMedico,
                    unfocusedBorderColor = GrisBorde,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            val filtrados = expedientesNube.filter {
                it.nombrePaciente.contains(busqueda, ignoreCase = true) ||
                    it.comunidad.contains(busqueda, ignoreCase = true)
            }

            when {
                cargando -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = AzulMedico)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Cargando expedientes de la nube...",
                                fontSize = 13.sp,
                                color = TextoSecundario
                            )
                        }
                    }
                }
                errorConexion || (!tieneConexion && expedientesNube.isEmpty()) -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, GrisBorde)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudOff,
                                    contentDescription = null,
                                    tint = Color(0xFFEF6C00),
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Sin conexión para consultar la nube",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextoPrincipal,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Verifica tu acceso a internet e intenta nuevamente.",
                                    fontSize = 13.sp,
                                    color = TextoSecundario,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { cargarDatos() },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AzulMedico)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reintentar", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                filtrados.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.FolderOpen,
                                contentDescription = null,
                                tint = TextoSecundario,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (expedientesNube.isEmpty()) {
                                    "No hay expedientes en la nube"
                                } else {
                                    "No hay coincidencias para \"$busqueda\""
                                },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextoPrincipal,
                                textAlign = TextAlign.Center
                            )
                            if (expedientesNube.isEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = { cargarDatos() },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Reintentar")
                                }
                            }
                        }
                    }
                }
                else -> {
                    Text(
                        text = "Mostrando ${filtrados.size} de ${expedientesNube.size} expedientes",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextoSecundario
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(filtrados) { expediente ->
                            TarjetaExpedienteMedico(
                                expediente = expediente,
                                onClick = { expedienteSeleccionado = expediente }
                            )
                        }
                    }
                }
            }
        }
    }

    // Diálogo con detalle completo del expediente seleccionado
    expedienteSeleccionado?.let { expediente ->
        val formatoFecha = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
        val fechaRegistroTexto = formatoFecha.format(Date(expediente.fechaRegistro))

        AlertDialog(
            onDismissRequest = { expedienteSeleccionado = null },
            containerColor = Color.White,
            title = {
                Column {
                    Text(
                        text = "Detalle del expediente",
                        fontSize = 12.sp,
                        color = TextoSecundario
                    )
                    Text(
                        text = expediente.nombrePaciente.ifBlank { "Paciente sin nombre" },
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = GrisBorde)
                    DetalleFila(
                        etiqueta = "Edad",
                        valor = "${expediente.edad.ifBlank { "--" }} años"
                    )
                    DetalleFila(
                        etiqueta = "Comunidad",
                        valor = expediente.comunidad.ifBlank { "Sin especificar" }
                    )
                    DetalleFila(
                        etiqueta = "Fecha y hora de cita",
                        valor = "${expediente.fechaCita.ifBlank { "--" }} · ${expediente.horaCita.ifBlank { "--" }}"
                    )
                    DetalleFila(
                        etiqueta = "Registrado",
                        valor = fechaRegistroTexto
                    )
                    HorizontalDivider(color = GrisBorde)
                    Text(
                        text = "Síntomas completos",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulMedico
                    )
                    Text(
                        text = expediente.sintomas.ifBlank { "Ningún síntoma especificado" },
                        fontSize = 14.sp,
                        color = TextoPrincipal
                    )
                    Text(
                        text = "Notas adicionales",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulMedico
                    )
                    Text(
                        text = expediente.notas.ifBlank { "Sin notas adicionales" },
                        fontSize = 14.sp,
                        color = TextoPrincipal
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { expedienteSeleccionado = null },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulMedico)
                ) {
                    Text("Cerrar", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun TarjetaExpedienteMedico(
    expediente: Expediente,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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
                    text = expediente.nombrePaciente.ifBlank { "Paciente sin nombre" },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AzulMedicoClaro
                ) {
                    Text(
                        text = "${expediente.edad.ifBlank { "--" }} años",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AzulMedico,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Comunidad: ${expediente.comunidad.ifBlank { "Sin especificar" }}",
                    fontSize = 13.sp,
                    color = TextoSecundario
                )
                Text(
                    text = "${expediente.fechaCita} · ${expediente.horaCita}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextoSecundario
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = GrisBorde)
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Síntomas: ${expediente.sintomas.ifBlank { "Ninguno registrado" }}",
                fontSize = 13.sp,
                color = TextoPrincipal,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Toca para ver el pre-diagnóstico completo",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = AzulMedico
            )
        }
    }
}

@Composable
private fun DetalleFila(
    etiqueta: String,
    valor: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = etiqueta,
            fontSize = 13.sp,
            color = TextoSecundario
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = valor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrincipal,
            textAlign = TextAlign.End
        )
    }
}

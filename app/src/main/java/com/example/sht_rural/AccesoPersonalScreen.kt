package com.example.sht_rural

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sht_rural.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AccesoPersonalScreen(
    onVolverClick: () -> Unit
) {
    var autenticado by remember { mutableStateOf(false) }
    var pinIngresado by remember { mutableStateOf("") }
    var errorPin by remember { mutableStateOf(false) }

    var expedientesNube by remember { mutableStateOf<List<Expediente>>(emptyList()) }
    var cargando by remember { mutableStateOf(false) }
    var busquedaComunidad by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    fun cargarDatos() {
        scope.launch {
            cargando = true
            expedientesNube = ApiClient.obtenerExpedientesNube()
            cargando = false
        }
    }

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
                    Text(text = "SHT-Rural · Nube", fontSize = 12.sp, color = TextoSecundario)
                    Text(
                        text = if (autenticado) "Panel Médico" else "Acceso de personal",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )
                }
            }

            if (autenticado) {
                FilledTonalButton(
                    onClick = { cargarDatos() },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = AzulMedicoClaro,
                        contentColor = AzulMedico
                    )
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Actualizar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (!autenticado) {
            // Pantalla de PIN médico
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
                    Text("Identificación médica", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                    Text(
                        text = "Ingresa el PIN institucional para consultar los expedientes sincronizados en PostgreSQL.",
                        fontSize = 13.sp,
                        color = TextoSecundario
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = pinIngresado,
                        onValueChange = {
                            pinIngresado = it
                            errorPin = false
                        },
                        label = { Text("PIN de acceso (Demo: 1234)") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = errorPin,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (errorPin) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("PIN incorrecto. Intenta de nuevo.", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = {
                            if (pinIngresado == "1234") {
                                autenticado = true
                                cargarDatos()
                            } else {
                                errorPin = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AzulMedico)
                    ) {
                        Text("Ingresar al panel", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // Vista de expedientes en PostgreSQL
            OutlinedTextField(
                value = busquedaComunidad,
                onValueChange = { busquedaComunidad = it },
                placeholder = { Text("Filtrar por comunidad o paciente...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            val filtrados = expedientesNube.filter {
                it.nombrePaciente.contains(busquedaComunidad, ignoreCase = true) ||
                        it.comunidad.contains(busquedaComunidad, ignoreCase = true)
            }

            Text(
                text = "Registros en servidor: ${filtrados.size}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoSecundario
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (cargando) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AzulMedico)
                }
            } else if (filtrados.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No se encontraron registros en la nube (verifica tu conexión).",
                        fontSize = 14.sp,
                        color = TextoSecundario
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(filtrados) { expediente ->
                        TarjetaExpedienteItem(expediente)
                    }
                }
            }
        }
    }
}
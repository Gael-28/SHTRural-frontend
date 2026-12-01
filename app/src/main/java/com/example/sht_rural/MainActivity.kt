package com.example.sht_rural

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.sht_rural.ui.theme.SHTRuralTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(this)
        val dao = database.expedienteDao()
        val authRepository = PacienteAuthRepository(this)

        setContent {
            SHTRuralTheme {
                val scope = rememberCoroutineScope()
                val expedientes by dao.obtenerTodosLosExpedientes().collectAsState(initial = emptyList())
                val pendientes = expedientes.count { !it.sincronizado }

                var pacienteActual by remember { mutableStateOf(authRepository.obtenerSesionActual()) }
                var irANuevaConsultaTrasAuth by remember { mutableStateOf(false) }
                var pantallaActual by remember {
                    mutableStateOf(if (pacienteActual != null) "inicio" else "bienvenida")
                }

                Surface(modifier = Modifier.fillMaxSize()) {
                    when (pantallaActual) {
                        "bienvenida" -> {
                            BienvenidaScreen(
                                onIniciarSesionClick = {
                                    irANuevaConsultaTrasAuth = false
                                    pantallaActual = "login"
                                },
                                onAgendarConsultaGratisClick = {
                                    irANuevaConsultaTrasAuth = true
                                    pantallaActual = "registro"
                                },
                                onAccesoPersonalClick = {
                                    irANuevaConsultaTrasAuth = false
                                    pantallaActual = "acceso_personal"
                                },
                            )
                        }
                        "login" -> {
                            LoginScreen(
                                onVolverClick = {
                                    irANuevaConsultaTrasAuth = false
                                    pantallaActual = "bienvenida"
                                },
                                onIrARegistroClick = {
                                    pantallaActual = "registro"
                                },
                                onValidarLogin = { correo, contrasena ->
                                    authRepository.validarLogin(correo, contrasena)
                                },
                                onLoginExitoso = { paciente ->
                                    pacienteActual = paciente
                                    pantallaActual = if (irANuevaConsultaTrasAuth) {
                                        irANuevaConsultaTrasAuth = false
                                        "nueva_consulta"
                                    } else {
                                        "inicio"
                                    }
                                },
                            )
                        }
                        "registro" -> {
                            RegistroScreen(
                                esParaAgendarConsulta = irANuevaConsultaTrasAuth,
                                onVolverClick = {
                                    irANuevaConsultaTrasAuth = false
                                    pantallaActual = "bienvenida"
                                },
                                onIrALoginClick = {
                                    pantallaActual = "login"
                                },
                                onRegistrarPaciente = { nombre, correo, contrasena, telefono ->
                                    authRepository.registrarPaciente(nombre, correo, contrasena, telefono)
                                },
                                onRegistroExitoso = { paciente ->
                                    pacienteActual = paciente
                                    pantallaActual = if (irANuevaConsultaTrasAuth) {
                                        irANuevaConsultaTrasAuth = false
                                        "nueva_consulta"
                                    } else {
                                        "inicio"
                                    }
                                },
                            )
                        }
                        "inicio" -> {
                            InicioScreen(
                                nombrePromotora = pacienteActual?.nombreCompleto ?: "Paciente",
                                pendientesPorEnviar = pendientes,
                                totalExpedientesLocales = expedientes.size,
                                onNuevaConsultaClick = { pantallaActual = "nueva_consulta" },
                                onExpedientesLocalesClick = { pantallaActual = "expedientes_locales" },
                                onCerrarSesionClick = {
                                    authRepository.cerrarSesion()
                                    pacienteActual = null
                                    irANuevaConsultaTrasAuth = false
                                    pantallaActual = "bienvenida"
                                }
                            )
                        }
                        "nueva_consulta" -> {
                            NuevaConsultaScreen(
                                onVolverClick = { pantallaActual = "inicio" },
                                onGuardarExpediente = { expediente ->
                                    scope.launch {
                                        dao.insertarExpediente(expediente)
                                        SincronizacionWorker.programarSincronizacion(this@MainActivity)
                                        pantallaActual = "inicio"
                                    }
                                }
                            )
                        }
                        "expedientes_locales" -> {
                            ExpedientesLocalesScreen(
                                expedientes = expedientes,
                                onVolverClick = { pantallaActual = "inicio" },
                                onSincronizarAhoraClick = {
                                    SincronizacionWorker.programarSincronizacion(this@MainActivity)
                                }
                            )
                        }
                        "acceso_personal" -> {
                            AccesoPersonalScreen(
                                onVolverClick = { pantallaActual = "bienvenida" }
                            )
                        }
                    }
                }
            }
        }
    }
}

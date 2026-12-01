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

        setContent {
            SHTRuralTheme {
                val scope = rememberCoroutineScope()
                val expedientes by dao.obtenerTodosLosExpedientes().collectAsState(initial = emptyList())
                val pendientes = expedientes.count { !it.sincronizado }

                var pantallaActual by remember { mutableStateOf("inicio") }

                Surface(modifier = Modifier.fillMaxSize()) {
                    when (pantallaActual) {
                        "inicio" -> {
                            InicioScreen(
                                pendientesPorEnviar = pendientes,
                                totalExpedientesLocales = expedientes.size,
                                onNuevaConsultaClick = { pantallaActual = "nueva_consulta" },
                                onProgramarCitaClick = { pantallaActual = "nueva_consulta" },
                                onExpedientesLocalesClick = { /* Siguiente pantalla */ },
                                onAccesoPersonalClick = { }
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
                                onVolverClick = { pantallaActual = "inicio" }
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.example.sht_rural

import android.content.Context
import android.util.Patterns
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class PacienteUsuario(
    val nombreCompleto: String,
    val correo: String,
    val contrasena: String,
    val telefono: String? = null,
)

sealed class AuthResult {
    data class Exito(val paciente: PacienteUsuario) : AuthResult()
    data class Error(val mensaje: String) : AuthResult()
}

class PacienteAuthRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    private val archivoPacientes: File
        get() = File(context.filesDir, "pacientes.json")

    private val archivoSesion: File
        get() = File(context.filesDir, "sesion_paciente.json")

    init {
        asegurarArchivoPacientes()
    }

    private fun copiarPacientesDesdeAssets() {
        val contenidoInicial = context.assets
            .open("pacientes.json")
            .bufferedReader()
            .use { it.readText() }
        archivoPacientes.writeText(contenidoInicial)
    }

    private fun asegurarArchivoPacientes() {
        if (!archivoPacientes.exists()) {
            copiarPacientesDesdeAssets()
            return
        }
        try {
            json.decodeFromString<List<PacienteUsuario>>(archivoPacientes.readText())
        } catch (_: Exception) {
            copiarPacientesDesdeAssets()
        }
    }

    fun obtenerPacientesRegistrados(): List<PacienteUsuario> {
        return try {
            asegurarArchivoPacientes()
            json.decodeFromString<List<PacienteUsuario>>(archivoPacientes.readText())
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun validarLogin(correoTexto: String, contrasenaTexto: String): AuthResult {
        val correo = correoTexto.trim().lowercase()
        val contrasena = contrasenaTexto

        if (correo.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            return AuthResult.Error("Ingresa un correo electrónico válido.")
        }
        if (contrasena.isBlank()) {
            return AuthResult.Error("Ingresa tu contraseña.")
        }

        val pacientes = obtenerPacientesRegistrados()
        val pacienteEncontrado = pacientes.firstOrNull { paciente ->
            paciente.correo.trim().equals(correo, ignoreCase = true) &&
                paciente.contrasena == contrasena
        }

        return if (pacienteEncontrado != null) {
            guardarSesion(pacienteEncontrado)
            AuthResult.Exito(pacienteEncontrado)
        } else {
            AuthResult.Error("Correo o contraseña incorrectos.")
        }
    }

    fun registrarPaciente(
        nombreTexto: String,
        correoTexto: String,
        contrasenaTexto: String,
        telefonoTexto: String,
    ): AuthResult {
        val nombreNormalizado = nombreTexto.trim().replace(Regex("\\s+"), " ")
        val correo = correoTexto.trim().lowercase()
        val contrasena = contrasenaTexto
        val telefonoLimpio = telefonoTexto.trim().takeIf { it.isNotEmpty() }

        if (nombreNormalizado.length < 3) {
            return AuthResult.Error("Ingresa tu nombre completo.")
        }
        if (correo.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            return AuthResult.Error("Ingresa un correo electrónico válido.")
        }
        if (contrasena.length < 4) {
            return AuthResult.Error("La contraseña debe tener al menos 4 caracteres.")
        }
        if (telefonoLimpio != null && telefonoLimpio.count { it.isDigit() } < 7) {
            return AuthResult.Error("Si ingresas teléfono, debe tener al menos 7 dígitos.")
        }

        val pacientesActuales = obtenerPacientesRegistrados().toMutableList()
        val yaExiste = pacientesActuales.any {
            it.correo.trim().equals(correo, ignoreCase = true)
        }
        if (yaExiste) {
            return AuthResult.Error("Ya existe una cuenta registrada con ese correo electrónico.")
        }

        val nuevoPaciente = PacienteUsuario(
            nombreCompleto = nombreNormalizado,
            correo = correo,
            contrasena = contrasena,
            telefono = telefonoLimpio,
        )
        pacientesActuales.add(nuevoPaciente)
        archivoPacientes.writeText(json.encodeToString(pacientesActuales))
        guardarSesion(nuevoPaciente)

        return AuthResult.Exito(nuevoPaciente)
    }

    fun guardarSesion(paciente: PacienteUsuario) {
        archivoSesion.writeText(json.encodeToString(paciente))
    }

    fun obtenerSesionActual(): PacienteUsuario? {
        return try {
            if (!archivoSesion.exists()) return null
            json.decodeFromString<PacienteUsuario>(archivoSesion.readText())
        } catch (_: Exception) {
            cerrarSesion()
            null
        }
    }

    fun cerrarSesion() {
        if (archivoSesion.exists()) {
            archivoSesion.delete()
        }
    }
}

package com.example.sht_rural

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "expedientes")
@Serializable
data class Expediente(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombrePaciente: String,
    val edad: String,
    val comunidad: String,
    val fechaCita: String,
    val horaCita: String,
    val sintomas: String,
    val notas: String,
    val fechaRegistro: Long = System.currentTimeMillis(),
    val sincronizado: Boolean = false
)
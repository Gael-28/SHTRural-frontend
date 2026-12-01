package com.example.sht_rural

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpedienteDao {

    // Guarda un expediente nuevo localmente (o lo actualiza si ya existe)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarExpediente(expediente: Expediente)

    // Obtiene todos los expedientes en tiempo real para mostrarlos en la pantalla "Expedientes locales"
    @Query("SELECT * FROM expedientes ORDER BY fechaRegistro DESC")
    fun obtenerTodosLosExpedientes(): Flow<List<Expediente>>

    // Obtiene solo los que faltan por subir a Railway (los que dicen "Por enviar")
    @Query("SELECT * FROM expedientes WHERE sincronizado = 0")
    suspend fun obtenerPendientesDeSincronizar(): List<Expediente>

    // Cambia el estado a "Sincronizado" cuando el servidor en Railway confirma que lo recibió
    @Query("UPDATE expedientes SET sincronizado = 1 WHERE id = :id")
    suspend fun marcarComoSincronizado(id: Int)
}
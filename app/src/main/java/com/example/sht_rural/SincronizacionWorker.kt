package com.example.sht_rural

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters

class SincronizacionWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val dao = AppDatabase.getDatabase(applicationContext).expedienteDao()
        val pendientes = dao.obtenerPendientesDeSincronizar()

        if (pendientes.isEmpty()) return Result.success()

        var todosEnviados = true

        for (expediente in pendientes) {
            val exito = ApiClient.enviarExpediente(expediente)
            if (exito) {
                dao.marcarComoSincronizado(expediente.id)
            } else {
                todosEnviados = false
            }
        }

        // Si alguno falló por señal inestable, WorkManager reintentará automáticamente después
        return if (todosEnviados) Result.success() else Result.retry()
    }

    companion object {
        // Función auxiliar para encolar la sincronización exigiendo conexión a Internet
        fun programarSincronizacion(context: Context) {
            val restricciones = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val trabajo = OneTimeWorkRequestBuilder<SincronizacionWorker>()
                .setConstraints(restricciones)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "sincronizar_expedientes_sht",
                ExistingWorkPolicy.REPLACE,
                trabajo
            )
        }
    }
}
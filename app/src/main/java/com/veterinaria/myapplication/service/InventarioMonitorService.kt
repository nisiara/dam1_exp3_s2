package com.veterinaria.myapplication.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log // SOLO USAMOS LOG.D
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

/*
Service que simula una tarea de fondo de larga duración, como monitorear el inventario,
reportando su estado SOLAMENTE mediante Logcat.
*/
class InventarioMonitorService : Service(), CoroutineScope {
	
	private var job: Job = Job()
	
	// Define el CoroutineContext para el Service.
	override val coroutineContext: CoroutineContext
		get() = Dispatchers.IO + job
	
	companion object {
		const val TAG = "MonitorService"
	}
	
	override fun onCreate() {
		super.onCreate()
		Log.d(TAG, "Servicio de Inventario: Creado")
	}
	
	override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
		Log.d(TAG, "Servicio de Inventario: Tarea iniciada (ID: $startId)")
		
		// Solo iniciar si la tarea anterior ha finalizado o ha sido cancelada
		if (job.isCompleted || !job.isActive) {
			job = Job() // Crear un nuevo Job para esta ejecución
		} else {
			Log.d(TAG, "Monitoreo ya activo. Ignorando nueva solicitud.")
			return START_STICKY
		}
		
		// Lanzamos la tarea de monitoreo dentro del CoroutineScope
		launch {
			try {
				Log.d(TAG, "Monitoreo Iniciado.")
				
				// Simulación de tarea de fondo de larga duración
				for (i in 1..5) {
					// Solo continuar si la Coroutine sigue activa (no ha sido cancelada)
					if (isActive) {
						Log.d(TAG, "Monitoreando Inventario... Ciclo $i de 5")
						delay(5000) // Esperar 5 segundos (simula el trabajo)
					}
				}
				Log.d(TAG, "Servicio de Inventario: Monitoreo completado. Deteniendo servicio.")
			} catch (e: Exception) {
				if (isActive) {
					Log.e(TAG, "Servicio de Inventario: Error inesperado", e)
				} else {
					Log.d(TAG, "Servicio de Inventario: Tarea cancelada.")
				}
			} finally {
				// Detener el servicio automáticamente al finalizar la tarea
				stopSelf(startId)
			}
		}
		
		// Retornar START_STICKY
		return START_STICKY
	}
	
	override fun onBind(intent: Intent?): IBinder? {
		// Este es un Started Service
		return null
	}
	
	override fun onDestroy() {
		Log.d(TAG, "Servicio de Inventario: Destruido")
		// Cancela todas las corrutinas asociadas a este Job
		job.cancel()
		super.onDestroy()
	}
}
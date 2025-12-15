package com.veterinaria.myapplication.presentation.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.Cursor
import android.os.BatteryManager
import android.os.Bundle
import android.os.PowerManager
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack // Vuelve el ícono de flecha
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.veterinaria.myapplication.provider.AjustesContract
import com.veterinaria.myapplication.service.InventarioMonitorService
import com.veterinaria.myapplication.ui.theme.VeterinariaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Clase para el modelo de datos de los animales
data class AnimalData(val nombre: String)

class AjusteActivity : ComponentActivity() {
	
	// Variables de estado para la información de la batería
	private var batteryLevelState = mutableStateOf("Desconocido")
	private var powerSaveModeState = mutableStateOf("Desconocido")
	private var batteryLevelIntState = mutableStateOf(-1)
	
	// El BroadcastReceiver para escuchar cambios en la batería y ahorro de energía
	private val batteryReceiver = object : BroadcastReceiver() {
		override fun onReceive(context: Context, intent: Intent) {
			when (intent.action) {
				Intent.ACTION_BATTERY_CHANGED -> {
					val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
					val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
					val batteryPct = (level * 100 / scale.toFloat()).toInt()
					
					batteryLevelState.value = "$batteryPct%"
					batteryLevelIntState.value = batteryPct
				}
				
				PowerManager.ACTION_POWER_SAVE_MODE_CHANGED -> {
					val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
					powerSaveModeState.value = if (powerManager.isPowerSaveMode) "Activado" else "Desactivado"
				}
			}
		}
	}
	
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()
		setContent {
			VeterinariaTheme {
				Surface(
					modifier = Modifier.fillMaxSize(),
					color = MaterialTheme.colorScheme.background
				) {
					AjusteContent(
						// Llama a finish() para volver a la Activity anterior (Bienvenida)
						onBackClick = { finish() },
						currentBatteryLevel = batteryLevelState.value,
						currentPowerSaveMode = powerSaveModeState.value,
						batteryPercentage = batteryLevelIntState.value
					)
				}
			}
		}
	}
	
	override fun onResume() {
		super.onResume()
		
		val batteryFilter = IntentFilter().apply {
			addAction(Intent.ACTION_BATTERY_CHANGED)
			addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
		}
		registerReceiver(batteryReceiver, batteryFilter)
		
		Log.d("AjusteActivity", "BroadcastReceiver de Batería Registrado")
		
		val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
		powerSaveModeState.value = if (powerManager.isPowerSaveMode) "Activado" else "Desactivado"
	}
	
	override fun onPause() {
		super.onPause()
		unregisterReceiver(batteryReceiver)
		
		Log.d("AjusteActivity", "BroadcastReceiver de Batería Desregistrado")
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjusteContent(
	onBackClick: () -> Unit, // Se mantiene solo el callback de regreso
	currentBatteryLevel: String,
	currentPowerSaveMode: String,
	batteryPercentage: Int
) {
	val context = LocalContext.current
	val scope = rememberCoroutineScope()
	
	val animalList = remember { mutableStateListOf<AnimalData>() }
	val isLoading = remember { mutableStateOf(false) }
	
	// Función para consultar el ContentProvider (se mantiene igual)
	val fetchAnimals: () -> Unit = {
		isLoading.value = true
		animalList.clear()
		scope.launch {
			try {
				withContext(Dispatchers.IO) {
					val cursor: Cursor? = context.contentResolver.query(
						AjustesContract.CONTENT_URI,
						null, null, null, null
					)
					
					cursor?.use { c ->
						val nombreIndex = c.getColumnIndexOrThrow(AjustesContract.AnimalEntry.COLUMN_NAME_NOMBRE)
						
						while (c.moveToNext()) {
							animalList.add(
								AnimalData(
									nombre = c.getString(nombreIndex)
								)
							)
						}
					}
				}
			} catch (e: Exception) {
				Log.e("AjusteActivity", "Error al consultar ContentProvider", e)
				withContext(Dispatchers.Main) {
					Toast.makeText(context, "Error al cargar datos: ${e.message}", Toast.LENGTH_LONG).show()
				}
			} finally {
				isLoading.value = false
			}
		}
	}
	
	// LaunchedEffect para el Toast de batería baja (Se mantiene)
	LaunchedEffect(batteryPercentage) {
		if (batteryPercentage in 0..20) {
			Toast.makeText(
				context,
				"¡ALERTA! Batería Baja: $batteryPercentage%. Considere el ahorro de energía.",
				Toast.LENGTH_LONG
			).show()
		}
	}
	
	// Funciones para manejar el Service (Se mantienen igual)
	val startService: () -> Unit = {
		val intent = Intent(context, InventarioMonitorService::class.java)
		context.startService(intent)
	}
	
	val stopService: () -> Unit = {
		val intent = Intent(context, InventarioMonitorService::class.java)
		context.stopService(intent)
	}
	
	Scaffold(
		topBar = {
			TopAppBar(
				title = {
					Text(
						text = "Ajustes de la Aplicación",
						fontWeight = FontWeight(700)
					)
				},
				navigationIcon = {
					// Botón para volver a la Activity anterior (Bienvenido)
					IconButton(onClick = onBackClick) {
						Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a Bienvenido")
					}
				}
			)
		}
	) { paddingValues ->
		Column(
			modifier = Modifier
				.fillMaxSize()
				.padding(paddingValues)
				.padding(16.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			// Sección de la batería
			Text("Nivel de Batería: $currentBatteryLevel", style = MaterialTheme.typography.bodyLarge)
			Text("Modo Ahorro de Energía: $currentPowerSaveMode", style = MaterialTheme.typography.bodyLarge)
			
			Spacer(modifier = Modifier.height(32.dp))
			
			// --- Control de Inventario (Started Service) ---
			Text(
				"Control de Inventario (Service - Logcat)",
				style = MaterialTheme.typography.titleSmall
			)
			Button(onClick = startService) {
				Text("Iniciar Monitoreo")
			}
			Button(onClick = stopService) {
				Text("Detener Monitoreo")
			}
			
			Spacer(modifier = Modifier.height(32.dp))
			
			// Botón y resultados del ContentProvider
			Button(onClick = fetchAnimals) {
				Text("Cargar Animales Famosos (ContentProvider)")
			}
			
			Spacer(modifier = Modifier.height(16.dp))
			
			// Mostrar resultados del ContentProvider
			if (isLoading.value) {
				CircularProgressIndicator()
			} else if (animalList.isNotEmpty()) {
				Text("Animales Cargados:", style = MaterialTheme.typography.titleSmall)
				LazyColumn(modifier = Modifier.weight(1f)) {
					items(animalList) { animal ->
						Text("- ${animal.nombre}")
					}
				}
			} else {
				Text("Presione el botón para cargar la lista de animales.")
			}
		}
	}
}
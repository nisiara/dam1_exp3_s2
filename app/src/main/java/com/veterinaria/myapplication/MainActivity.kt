package com.veterinaria.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.veterinaria.myapplication.presentation.ui.AppNavigation
import com.veterinaria.myapplication.presentation.ui.MenuDrawer
import com.veterinaria.myapplication.presentation.ui.VeterinariaRoutes
import com.veterinaria.myapplication.presentation.viewmodel.ConsultaViewModel
import com.veterinaria.myapplication.presentation.viewmodel.FarmaciaViewModel
import com.veterinaria.myapplication.ui.theme.VeterinariaTheme
import kotlinx.coroutines.launch

// IMPORTACIONES REQUERIDAS PARA VISTA ACTIVITY
import android.content.Context
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import com.veterinaria.myapplication.presentation.ui.AjusteActivity

class MainActivity : ComponentActivity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()
		setContent {
			VeterinariaTheme {
				Surface(
					modifier = Modifier.fillMaxSize(),
					color = MaterialTheme.colorScheme.background
				) {
					VeterinariaApp()
				}
			}
		}
	}
}

@Composable
fun VeterinariaApp() {
	val navController = rememberNavController()
	val navBackStackEntry by navController.currentBackStackEntryAsState()
	val currentRoute = navBackStackEntry?.destination?.route
	
	val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
	val scope = rememberCoroutineScope()
	val context = LocalContext.current // <-- Obtener el contexto
	
	val onOpenDrawer: () -> Unit = {
		scope.launch { drawerState.open() }
	}
	
	val consultaViewModel: ConsultaViewModel = viewModel()
	val farmaciaViewModel: FarmaciaViewModel = viewModel()
	
	ModalNavigationDrawer(
		drawerState = drawerState,
		drawerContent = {
			MenuDrawer(
				currentRoute = currentRoute,
				onCloseDrawer = {
					scope.launch { drawerState.close() }
				},
				onNavigate = { route ->
//					navController.popBackStack(VeterinariaRoutes.BIENVENIDA, inclusive = false)
//					navController.navigate(route)
					if (route == VeterinariaRoutes.AJUSTES_ACTIVITY) {
						scope.launch { drawerState.close() }
						//Creación de Intent para abrir AjusteActivity
						val intent = Intent(context, AjusteActivity::class.java)
						//Se lanza el Activity
						context.startActivity(intent)
					}
					else {
						navController.popBackStack(VeterinariaRoutes.BIENVENIDA, inclusive = false)
						navController.navigate(route)
					}
				}
			)
		}
	) {
		AppNavigation(
			navController = navController,
			consultaViewModel = consultaViewModel,
			farmaciaViewModel = farmaciaViewModel,
			onOpenDrawer = onOpenDrawer
		)
	}
}

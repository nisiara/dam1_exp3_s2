package com.veterinaria.myapplication.presentation.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.veterinaria.myapplication.presentation.viewmodel.ConsultaViewModel
import com.veterinaria.myapplication.presentation.viewmodel.FarmaciaViewModel

object VeterinariaRoutes {
	const val SPLASH = "splash"
	const val BIENVENIDA = "Bienvenida"
	const val TUTOR = "tutor"
	const val MASCOTA = "mascota"
	const val CONSULTA = "consulta"
	const val RESUMEN_CONSULTA = "resumenConsulta"
	
	
	// Flujo de Farmacia
	const val CLIENTE = "cliente"
	const val MEDICAMENTO = "medicamento"
	const val RESUMEN_FARMACIA = "resumenFarmacia"
	const val AJUSTES_ACTIVITY = "ajustesActivity"
}

@Composable
fun AppNavigation(
	navController: NavHostController,
	consultaViewModel: ConsultaViewModel,
	farmaciaViewModel: FarmaciaViewModel,
	onOpenDrawer: () -> Unit
) {
	NavHost(
		navController = navController,
		startDestination = VeterinariaRoutes.SPLASH,
		enterTransition = { fadeIn(animationSpec = tween(1500)) },
		exitTransition = { fadeOut(animationSpec = tween(1500)) },
		popEnterTransition = { fadeIn(animationSpec = tween(1500)) },
		popExitTransition = { fadeOut(animationSpec = tween(1500)) }
	) {
		
		// --- 0. SPLASH SCREEN (NUEVA IMPLEMENTACIÓN) ---
		composable(
			VeterinariaRoutes.SPLASH
		) {
			SplashScreen(
				onTimeOut = {
					// Navega al menú principal y limpia la pila para que no se pueda volver al splash
					navController.popBackStack()
					navController.navigate(VeterinariaRoutes.BIENVENIDA)
				}
			)
		}
		
		// --- 1. BIENVENIDA ---
		composable(VeterinariaRoutes.BIENVENIDA) {
			BienvenidaScreen(
//					onConsultaClick = { navController.navigate(VeterinariaRoutes.TUTOR) },
//					onFarmaciaClick = { navController.navigate(VeterinariaRoutes.CLIENTE) },
				onOpenDrawer = onOpenDrawer // Se añade para permitir abrir el drawer
			)
		}
		
		// --- 2. TUTOR SCREEN ---
		composable(VeterinariaRoutes.TUTOR) {
			TutorScreen(
				viewModel = consultaViewModel,
				onNextClick = { navController.navigate(VeterinariaRoutes.MASCOTA) },
				onOpenDrawer = onOpenDrawer
			)
			
		}
		
		// --- 3. MASCOTA SCREEN ---
		composable(VeterinariaRoutes.MASCOTA) {
			MascotaScreen(
				viewModel = consultaViewModel,
				onBackClick = { navController.popBackStack() },
				onNextClick = { navController.navigate(VeterinariaRoutes.CONSULTA) },
				onOpenDrawer = onOpenDrawer
			)
		}
		
		// --- 4. CONSULTA SCREEN  ---
		composable(VeterinariaRoutes.CONSULTA) {
			ConsultaScreen(
				viewModel = consultaViewModel,
				onBackClick = { navController.popBackStack() },
				onNextClick = { navController.navigate(VeterinariaRoutes.RESUMEN_CONSULTA) },
				onOpenDrawer = onOpenDrawer
			)
		}
		
		// --- 5. RESUMEN SCREEN ---
		composable(VeterinariaRoutes.RESUMEN_CONSULTA) {
			ResumenScreen(
				viewModel = consultaViewModel,
				// Los Resumenes no usan Drawer, pero al volver aquí queremos ir al inicio
				onDoneClick = {
					navController.popBackStack(VeterinariaRoutes.BIENVENIDA, inclusive = false)
				}
			)
		}
		
		// ---------------------------------------------------------------------
		// --- FLUJO DE FARMACIA (Cliente -> Medicamento -> Resumen) ---
		// ---------------------------------------------------------------------
		
		// --- 6. CLIENTE SCREEN (Implementado) ---
		composable(VeterinariaRoutes.CLIENTE) {
			ClienteScreen(
				viewModel = farmaciaViewModel,
				onBackClick = {
					navController.popBackStack(VeterinariaRoutes.BIENVENIDA, inclusive = false)
				},
				onNextClick = {
					navController.navigate(VeterinariaRoutes.MEDICAMENTO)
				},
				onOpenDrawer = onOpenDrawer
			)
		}
		
		// --- 7. MEDICAMENTO SCREEN (Pendiente) ---
		composable(VeterinariaRoutes.MEDICAMENTO) {
			MedicamentoScreen(
				viewModel = farmaciaViewModel,
				onBackClick = {
					navController.popBackStack()
				},
				onNextClick = {
					navController.navigate(VeterinariaRoutes.RESUMEN_FARMACIA)
				},
				onOpenDrawer = onOpenDrawer
			)
		}
		
		// --- 8. RESUMEN FARMACIA SCREEN ---
		composable(VeterinariaRoutes.RESUMEN_FARMACIA) {
			ResumenFarmaciaScreen(
				viewModel = farmaciaViewModel,
				onDoneClick = {
					navController.popBackStack(VeterinariaRoutes.BIENVENIDA, inclusive = false)
				}
			)
		}
	}
}

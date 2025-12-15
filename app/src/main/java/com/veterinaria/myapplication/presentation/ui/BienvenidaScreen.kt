package com.veterinaria.myapplication.presentation.ui

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button       // <-- NUEVO IMPORT para Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext // <-- NUEVO IMPORT para obtener el Contexto
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.veterinaria.myapplication.R
import androidx.core.net.toUri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BienvenidaScreen(onOpenDrawer: () -> Unit) {
	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text("Bienvenido", fontWeight = FontWeight(700)) },
				navigationIcon = {
					IconButton(onClick = onOpenDrawer) {
						Icon(Icons.Default.Menu, contentDescription = "Abrir Menú")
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
			Image(
				painter = painterResource(id = R.drawable.img_home),
				contentDescription = "Imagen de bienvenida con animales",
				modifier = Modifier.weight(1f)
			)
			Spacer(modifier = Modifier.height(8.dp))
			Text(
				text = "Utilice el menú lateral para acceder a las diferentes secciones de la aplicación. Gestiona consultas y farmacia.",
				style = MaterialTheme.typography.bodyLarge,
				textAlign = TextAlign.Center
			)
			
			Spacer(modifier = Modifier.height(16.dp))
			
			//IMPLICIT INTENT
			val context = LocalContext.current
			Button(
				onClick = {
					val url = "https://vetrock.cl/"
					val intent = Intent(Intent.ACTION_VIEW, url.toUri())
					context.startActivity(intent)
				},
				modifier = Modifier.fillMaxWidth().height(50.dp)
			) {
				Text("Visitar Web (Implicit Intent)")
			}
		}
	}
}
package com.veterinaria.myapplication.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.BaseColumns
import android.util.Log


// 1. CONTRATO (Definición de URIs y Columnas)
object AjustesContract {
	const val AUTHORITY = "com.veterinaria.myapplication.ajustesprovider"
	val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/animales")
	
	object AnimalEntry : BaseColumns {
		const val COLUMN_NAME_NOMBRE = "nombre"
	}
}

// ------------------------------------------
// 2. CONTENT PROVIDER SIMULADO
// ------------------------------------------
class AjustesProvider : ContentProvider() {
	
	private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
		addURI(AjustesContract.AUTHORITY, "animales", 1)
	}
	
	// Datos simulados: Lista simple de solo nombres
	private val mockAnimals = listOf(
		"El Correcaminos",
		"Wile E. Coyote",
		"Droopy",
		"Pato Lucas",
		"Piolín",
		"Silvestre"
	)
	
	override fun onCreate(): Boolean {
		Log.d("AjustesProvider", "ContentProvider creado exitosamente.")
		return true // Inicialización exitosa
	}
	
	override fun query(
		uri: Uri,
		projection: Array<out String>?,
		selection: String?,
		selectionArgs: Array<out String>?,
		sortOrder: String?
	): Cursor? {
		return when (uriMatcher.match(uri)) {
			1 -> {
				// Definir las columnas que devolverá el Cursor (solo _ID y NOMBRE)
				val columns = arrayOf(
					BaseColumns._ID,
					AjustesContract.AnimalEntry.COLUMN_NAME_NOMBRE
				)
				val matrixCursor = MatrixCursor(columns)
				
				mockAnimals.forEachIndexed { index, nombre ->
					// El ID se obtiene del índice + 1
					matrixCursor.addRow(arrayOf(index + 1, nombre))
				}
				matrixCursor
			}
			else -> throw IllegalArgumentException("URI Desconocida: $uri")
		}
	}
	
	// Métodos requeridos, pero sin funcionalidad para esta simulación:
	override fun getType(uri: Uri): String? = null
	override fun insert(uri: Uri, values: ContentValues?): Uri? = throw UnsupportedOperationException("Insert no soportado")
	override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = throw UnsupportedOperationException("Delete no soportado")
	override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = throw UnsupportedOperationException("Update no soportado")
}
package com.veterinaria.myapplication.data

class Consulta(
	val idConsulta: Int,
	val tipo: TipoConsulta,
	val valorTotal: Double, // Almacena el valor FINAL después de descuentos
	val hora: String,
	val mascota: Mascota,
	val nombreVeterinario: String
) {}
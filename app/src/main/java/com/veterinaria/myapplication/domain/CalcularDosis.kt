package com.veterinaria.myapplication.domain

object CalcularDosis {
	/*
	Calcula la dosis de vacuna recomendada en mililitros (ml) basada en el peso y la edad.
	@param pesoMascota Peso en kg (Double).
	@param edadMascota Edad en años (Int).
	@return Dosis recomendada en ml (Double).
	*/
	fun calcularDosisRecomendada(pesoMascota: Double, edadMascota: Int): Double {
		var dosisBase = 5.0
		
		if (edadMascota in 0..3) {
			when {
				pesoMascota <= 1.0 -> dosisBase = 2.0
				pesoMascota > 1.0 && pesoMascota <= 2.0 -> dosisBase = 3.0
				pesoMascota > 2.0 && pesoMascota <= 3.0 -> dosisBase = 4.0
				else -> dosisBase
			}
		} else if (edadMascota in 4..6) {
			when {
				pesoMascota in 3.0..4.0 -> dosisBase = 5.0
				pesoMascota > 4.0 && pesoMascota <= 6.0 -> dosisBase = 6.0
				else -> dosisBase *= 2.0
			}
		} else {
			dosisBase *= 3.0
		}
		
		return dosisBase
	}
}
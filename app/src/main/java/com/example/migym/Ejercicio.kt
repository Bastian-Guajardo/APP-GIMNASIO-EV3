package com.example.migym

import java.io.Serializable

data class Ejercicio(
    val nombre: String,
    val grupo: String,
    var series: Int,
    val descanso: String = "60 seg"
) : Serializable

package com.example.migym

import com.google.firebase.auth.FirebaseAuth

object MisEjercicios {

    // Cada usuario tiene su propia lista. La clave es el UID que entrega Firebase
    // al iniciar sesion, asi dos cuentas distintas no comparten los ejercicios.
    private val listasPorUsuario = mutableMapOf<String, MutableList<Ejercicio>>()

    // UID del usuario con la sesion abierta. Si no hay nadie, usamos "invitado".
    private val uidActual: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: "invitado"

    // Ejercicios con los que parte un usuario la primera vez que entra.
    private fun rutinaInicial() = mutableListOf(
        Ejercicio("", "Press de Banca", "Pecho", 4, "90 seg"),
        Ejercicio("", "Sentadillas con Barra", "Piernas", 4, "120 seg"),
        Ejercicio("", "Dominadas", "Espalda", 3, "60 seg"),
        Ejercicio("", "Press Militar", "Hombros", 3, "60 seg"),
        Ejercicio("", "Curl de Biceps", "Brazos", 3, "45 seg"),
        Ejercicio("", "Crunch Abdominal", "Abdomen", 4, "30 seg")
    )

    // Devuelve la lista del usuario actual. getOrPut la crea la primera vez
    // y despues siempre entrega la misma, con los cambios que haya hecho.
    val lista: MutableList<Ejercicio>
        get() = listasPorUsuario.getOrPut(uidActual) { rutinaInicial() }

    fun agregar(nombre: String, grupo: String): Boolean {
        if (lista.any { it.nombre.equals(nombre, ignoreCase = true) }) {
            return false
        }
        lista.add(Ejercicio("", nombre, grupo, 3, "60 seg"))
        return true
    }

    fun quitar(nombre: String) {
        lista.removeAll { it.nombre.equals(nombre, ignoreCase = true) }
    }
}

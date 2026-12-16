package com.example.migym

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class NuevoEjercicioActivity : AppCompatActivity() {

    // Claves de los datos que puede enviar Agregar al tocar el "+" del catalogo
    companion object {
        const val EXTRA_NOMBRE = "NOMBRE"
        const val EXTRA_GRUPO = "GRUPO"
        const val EXTRA_DESCANSO = "DESCANSO"
    }

    private lateinit var edtNombreEjercicio: EditText
    private lateinit var edtGrupoEjercicio: EditText
    private lateinit var edtDescansoEjercicio: EditText
    private lateinit var btnGuardarEjercicio: Button
    private lateinit var btnVolverDeNuevo: Button
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nuevo_ejercicio)

        db = FirebaseFirestore.getInstance()

        // Enlazamos las vistas del layout con findViewById
        edtNombreEjercicio = findViewById(R.id.edtNombreEjercicio)
        edtGrupoEjercicio = findViewById(R.id.edtGrupoEjercicio)
        edtDescansoEjercicio = findViewById(R.id.edtDescansoEjercicio)
        btnGuardarEjercicio = findViewById(R.id.btnGuardarEjercicio)
        btnVolverDeNuevo = findViewById(R.id.btnVolverDeNuevo)

        // Si se abrio desde el "+" del catalogo, los campos parten con esos datos.
        // Si se abrio desde "Nuevo ejercicio", no llega nada y quedan vacios.
        edtNombreEjercicio.setText(intent.getStringExtra(EXTRA_NOMBRE) ?: "")
        edtGrupoEjercicio.setText(intent.getStringExtra(EXTRA_GRUPO) ?: "")
        edtDescansoEjercicio.setText(intent.getStringExtra(EXTRA_DESCANSO) ?: "")
    }

    // Funcion vinculada mediante android:onClick en el XML para el boton Guardar
    fun onGuardarEjercicioClick(view: View) {
        val nombre = edtNombreEjercicio.text.toString().trim()
        val grupo = edtGrupoEjercicio.text.toString().trim()
        val descanso = edtDescansoEjercicio.text.toString().trim()

        // 1. Validar nombre vacio
        if (nombre.isEmpty()) {
            edtNombreEjercicio.error = "Ingrese el nombre del ejercicio"
            edtNombreEjercicio.requestFocus()
            return
        }

        // 2. Validar grupo muscular vacio
        if (grupo.isEmpty()) {
            edtGrupoEjercicio.error = "Ingrese el grupo muscular"
            edtGrupoEjercicio.requestFocus()
            return
        }

        // 3. Validar descanso vacio
        if (descanso.isEmpty()) {
            edtDescansoEjercicio.error = "Ingrese el descanso entre series"
            edtDescansoEjercicio.requestFocus()
            return
        }

        // Los nombres de los campos son los mismos de la data class Ejercicio.
        // Las series no se piden en el formulario: parten en 0.
        val datos = hashMapOf(
            "nombre" to nombre,
            "grupo" to grupo,
            "series" to 0,
            "descanso" to descanso
        )

        // Apagamos el boton mientras guarda, para que dos toques no creen dos ejercicios
        btnGuardarEjercicio.isEnabled = false
        btnGuardarEjercicio.text = getString(R.string.btn_guardando)

        // Guardar en usuarios / UID / ejercicios. add() crea el ID automatico.
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        db.collection("usuarios").document(uid).collection("ejercicios")
            .add(datos)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Ejercicio guardado: $nombre", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    // No se guardo: el formulario sigue abierto para intentarlo otra vez
                    btnGuardarEjercicio.isEnabled = true
                    btnGuardarEjercicio.text = getString(R.string.btn_guardar_ejercicio)
                    Toast.makeText(
                        this,
                        "Error al guardar: ${task.exception?.localizedMessage}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    // Funcion vinculada mediante android:onClick en el XML para volver a Agregar
    fun onVolverDeNuevoClick(view: View) {
        finish()
    }
}

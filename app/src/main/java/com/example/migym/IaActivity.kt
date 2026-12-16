package com.example.migym

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class IaActivity : AppCompatActivity() {

    private lateinit var edtPromptIA: EditText
    private lateinit var btnPreguntarIA: Button
    private lateinit var txtRespuestaIA: TextView
    private lateinit var btnVolverDeIA: Button
    private lateinit var btnCerrarIA: Button
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia)

        db = FirebaseFirestore.getInstance()

        // Enlazamos las vistas del layout con findViewById
        edtPromptIA = findViewById(R.id.edtPromptIA)
        btnPreguntarIA = findViewById(R.id.btnPreguntarIA)
        txtRespuestaIA = findViewById(R.id.txtRespuestaIA)
        btnVolverDeIA = findViewById(R.id.btnVolverDeIA)
        btnCerrarIA = findViewById(R.id.btnCerrarIA)
    }

    // Funcion vinculada mediante android:onClick en el XML para consultar a la IA
    fun onPreguntarIAClick(view: View) {
        val consulta = edtPromptIA.text.toString().trim()

        // Validar campo vacio con .error y requestFocus()
        if (consulta.isEmpty()) {
            edtPromptIA.error = "Ingrese su consulta para el Entrenador IA"
            edtPromptIA.requestFocus()
            return
        }

        // Apagamos el boton hasta tener la respuesta, para no enviar dos consultas
        btnPreguntarIA.isEnabled = false
        leerEjercicios(consulta)
    }

    // Primera parte: lee los ejercicios de la cuenta y arma un texto con una linea por cada uno.
    // Se lee cada vez que se toca el boton, asi la IA trabaja con los datos de ese momento.
    private fun leerEjercicios(consulta: String) {
        txtRespuestaIA.text = getString(R.string.ia_leyendo)

        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        db.collection("usuarios").document(uid).collection("ejercicios")
            .orderBy("nombre")
            .get()
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.e("IaActivity", "Error al leer los ejercicios", task.exception)
                    mostrarRespuesta(getString(R.string.ia_error))
                } else if (task.result.isEmpty) {
                    // Sin ejercicios no hay con que trabajar: no se consulta a Gemini
                    mostrarRespuesta(getString(R.string.ia_sin_ejercicios))
                } else {
                    var listaEjercicios = ""
                    for (documento in task.result) {
                        listaEjercicios += getString(
                            R.string.ia_linea_ejercicio,
                            documento.getString("nombre") ?: "",
                            documento.getString("grupo") ?: "",
                            documento.getLong("series") ?: 0L,
                            documento.getString("descanso") ?: ""
                        )
                    }
                    consultarGemini(consulta, listaEjercicios)
                }
            }
    }

    // Segunda parte: envia la instruccion a Gemini y muestra su respuesta.
    // La instruccion solo lleva la consulta y los ejercicios, nunca el correo ni el UID.
    private fun consultarGemini(consulta: String, listaEjercicios: String) {
        txtRespuestaIA.text = getString(R.string.ia_pensando)

        // generateContent demora, por eso va en una corrutina y la pantalla no se congela
        lifecycleScope.launch {
            try {
                val modelo = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(getString(R.string.modelo_gemini))
                val instruccion = getString(R.string.instruccion_ia, consulta, listaEjercicios)
                val respuesta = modelo.generateContent(instruccion)
                mostrarRespuesta(respuesta.text ?: getString(R.string.ia_error))
            } catch (e: Exception) {
                // Sin conexion o con un error de Gemini, la app sigue abierta.
                // El detalle tecnico queda en Logcat y la persona ve un texto claro
                Log.e("IaActivity", "Error al consultar a Gemini", e)
                mostrarRespuesta(getString(R.string.ia_error))
            }
        }
    }

    // Escribe el resultado en el area de respuesta y vuelve a encender el boton
    private fun mostrarRespuesta(texto: String) {
        txtRespuestaIA.text = texto
        btnPreguntarIA.isEnabled = true
    }

    // Funcion vinculada mediante android:onClick en el XML para cerrar / volver a la lista con finish()
    fun onCerrarIAClick(view: View) {
        finish()
    }
}

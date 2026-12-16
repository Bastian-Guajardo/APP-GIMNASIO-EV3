package com.example.migym

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class IaActivity : AppCompatActivity() {

    private lateinit var edtPromptIA: EditText
    private lateinit var btnPreguntarIA: Button
    private lateinit var txtRespuestaIA: TextView
    private lateinit var btnVolverDeIA: Button
    private lateinit var btnCerrarIA: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia)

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

        Toast.makeText(this, getString(R.string.msg_ia_procesando), Toast.LENGTH_SHORT).show()
        txtRespuestaIA.text = "Respuesta del Entrenador IA para: \"$consulta\":\n\nTe recomiendo entrenar con constancia, progresar en peso o repeticiones cada semana, descansar entre 60 y 90 segundos por serie y mantenerte hidratado."
    }

    // Funcion vinculada mediante android:onClick en el XML para cerrar / volver a la lista con finish()
    fun onCerrarIAClick(view: View) {
        finish()
    }
}

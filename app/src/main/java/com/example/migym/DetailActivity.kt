package com.example.migym

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DetailActivity : AppCompatActivity() {

    // Las claves del Intent viven aqui, en la pantalla que recibe los datos.
    // Asi la Lista y el Detalle usan la misma constante y no un texto escrito
    // a mano en cada archivo, donde una letra distinta pasaria sin error de
    // compilacion y el dato llegaria vacio.
    companion object {
        const val EXTRA_ID = "ID"
        const val EXTRA_NOMBRE = "NOMBRE"
        const val EXTRA_GRUPO = "GRUPO"
        const val EXTRA_SERIES = "SERIES"
        const val EXTRA_DESCANSO = "DESCANSO"
    }

    private lateinit var txtDetalleNombre: TextView
    private lateinit var txtDetalleGrupo: TextView
    private lateinit var txtDetalleSeries: TextView
    private lateinit var txtDetalleDescanso: TextView
    private lateinit var btnQuitarEjercicio: Button
    private lateinit var btnVolverLista: Button

    private lateinit var db: FirebaseFirestore

    private var idEjercicio: String = ""
    private var nombreEjercicio: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        db = FirebaseFirestore.getInstance()

        // Enlazamos las vistas del layout con findViewById
        txtDetalleNombre = findViewById(R.id.txtDetalleNombre)
        txtDetalleGrupo = findViewById(R.id.txtDetalleGrupo)
        txtDetalleSeries = findViewById(R.id.txtDetalleSeries)
        txtDetalleDescanso = findViewById(R.id.txtDetalleDescanso)
        btnQuitarEjercicio = findViewById(R.id.btnQuitarEjercicio)
        btnVolverLista = findViewById(R.id.btnVolverLista)

        // Recibimos los datos enviados por la pantalla de la lista usando getStringExtra y getIntExtra
        idEjercicio = intent.getStringExtra(EXTRA_ID) ?: ""
        nombreEjercicio = intent.getStringExtra(EXTRA_NOMBRE) ?: ""
        val grupo = intent.getStringExtra(EXTRA_GRUPO) ?: "General"
        val series = intent.getIntExtra(EXTRA_SERIES, 0)
        val descanso = intent.getStringExtra(EXTRA_DESCANSO) ?: "60 seg"

        txtDetalleNombre.text = nombreEjercicio
        txtDetalleGrupo.text = grupo
        txtDetalleSeries.text =
            resources.getQuantityString(R.plurals.detalle_series_valor, series, series)
        txtDetalleDescanso.text = descanso
    }

    // Funcion vinculada mediante android:onClick en el XML para eliminar el ejercicio
    fun onQuitarEjercicioClick(view: View) {
        // Apagamos el boton mientras Firestore responde
        btnQuitarEjercicio.isEnabled = false
        btnQuitarEjercicio.text = getString(R.string.btn_eliminando)

        // Se elimina por el ID del documento y no por el nombre, porque dos
        // ejercicios pueden llamarse igual y el ID nunca se repite
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        db.collection("usuarios").document(uid).collection("ejercicios").document(idEjercicio)
            .delete()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Ejercicio eliminado: $nombreEjercicio", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    // No se elimino: seguimos en el Detalle para intentarlo otra vez
                    btnQuitarEjercicio.isEnabled = true
                    btnQuitarEjercicio.text = getString(R.string.btn_quitar_ejercicio)
                    Toast.makeText(
                        this,
                        "Error al eliminar: ${task.exception?.localizedMessage}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    // Funcion vinculada mediante android:onClick en el XML para volver a la lista
    fun onVolverListaClick(view: View) {
        finish()
    }
}

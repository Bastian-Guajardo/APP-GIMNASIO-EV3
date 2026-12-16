package com.example.migym

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AddActivity : AppCompatActivity() {

    private lateinit var spnGrupoMuscular: Spinner
    private lateinit var edtBuscarEjercicio: EditText
    private lateinit var btnBuscarEjercicio: Button
    private lateinit var layoutEjercicios: LinearLayout
    private lateinit var btnIrNuevoEjercicio: Button
    private lateinit var btnVolverDeAgregar: Button

    private val arreglosPorGrupo = intArrayOf(
        R.array.ejercicios_pecho,
        R.array.ejercicios_espalda,
        R.array.ejercicios_piernas,
        R.array.ejercicios_brazos,
        R.array.ejercicios_abdomen
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add)

        // Enlazamos las vistas del layout con findViewById
        spnGrupoMuscular = findViewById(R.id.spnGrupoMuscular)
        edtBuscarEjercicio = findViewById(R.id.edtBuscarEjercicio)
        btnBuscarEjercicio = findViewById(R.id.btnBuscarEjercicio)
        layoutEjercicios = findViewById(R.id.layoutEjercicios)
        btnIrNuevoEjercicio = findViewById(R.id.btnIrNuevoEjercicio)
        btnVolverDeAgregar = findViewById(R.id.btnVolverDeAgregar)

        spnGrupoMuscular.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(padre: AdapterView<*>?, vista: View?, posicion: Int, id: Long) {
                mostrarEjercicios(posicion)
            }

            override fun onNothingSelected(padre: AdapterView<*>?) {
            }
        }
    }

    // Funcion vinculada mediante android:onClick en el XML para el boton Buscar
    fun onBuscarClick(view: View) {
        val buscado = edtBuscarEjercicio.text.toString().trim()

        // Validar campo vacio con .error y requestFocus()
        if (buscado.isEmpty()) {
            edtBuscarEjercicio.error = "Ingrese un término de búsqueda"
            edtBuscarEjercicio.requestFocus()
            return
        }

        val opcionSpinner = spnGrupoMuscular.selectedItem.toString()
        Toast.makeText(this, "Grupo: $opcionSpinner | Buscado: $buscado", Toast.LENGTH_SHORT).show()
    }

    // Funcion vinculada mediante android:onClick en el XML para abrir el formulario vacio
    fun onIrNuevoEjercicioClick(view: View) {
        val intent = Intent(this, NuevoEjercicioActivity::class.java)
        startActivity(intent)
    }

    // Funcion vinculada mediante android:onClick en el XML para volver a la Lista
    fun onVolverDeAgregarClick(view: View) {
        finish()
    }

    private fun mostrarEjercicios(posicionGrupo: Int) {
        val ejercicios = resources.getStringArray(arreglosPorGrupo[posicionGrupo])
        val grupoSeleccionado = spnGrupoMuscular.selectedItem.toString()

        layoutEjercicios.removeAllViews()

        for (ejercicio in ejercicios) {
            val fila = layoutInflater.inflate(R.layout.item_ejercicio, layoutEjercicios, false)
            val txtNombre = fila.findViewById<TextView>(R.id.txtNombreEjercicio)
            val txtInfo = fila.findViewById<TextView>(R.id.txtInfoEjercicio)
            val btnAgregar = fila.findViewById<Button>(R.id.btnAccionEjercicio)

            txtNombre.text = ejercicio
            txtInfo.text = grupoSeleccionado
            btnAgregar.text = getString(R.string.btn_mas)

            // El "+" abre el formulario con los datos del catalogo ya puestos
            btnAgregar.setOnClickListener {
                val intent = Intent(this, NuevoEjercicioActivity::class.java).apply {
                    putExtra(NuevoEjercicioActivity.EXTRA_NOMBRE, ejercicio)
                    putExtra(NuevoEjercicioActivity.EXTRA_GRUPO, grupoSeleccionado)
                    putExtra(NuevoEjercicioActivity.EXTRA_DESCANSO, getString(R.string.descanso_sugerido))
                }
                startActivity(intent)
            }

            layoutEjercicios.addView(fila)
        }
    }
}

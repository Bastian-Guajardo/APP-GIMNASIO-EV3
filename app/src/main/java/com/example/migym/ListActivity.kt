package com.example.migym

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

class ListActivity : AppCompatActivity() {

    private lateinit var rvEjercicios: RecyclerView
    private lateinit var txtListaVacia: TextView
    private lateinit var btnAbrirIA: Button
    private lateinit var btnNuevaRutina: Button
    private lateinit var btnCerrarSesion: Button

    private lateinit var adapter: EjercicioAdapter
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    // Parte vacia: los ejercicios llegan desde Firestore en onResume
    private val listaEjercicios = mutableListOf<Ejercicio>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Enlazamos las vistas del layout con findViewById
        rvEjercicios = findViewById(R.id.rvEjercicios)
        txtListaVacia = findViewById(R.id.txtListaVacia)
        btnAbrirIA = findViewById(R.id.btnAbrirIA)
        btnNuevaRutina = findViewById(R.id.btnNuevaRutina)
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion)

        // Configurar RecyclerView
        rvEjercicios.layoutManager = LinearLayoutManager(this)

        adapter = EjercicioAdapter(
            listaEjercicios = listaEjercicios,
            onItemClick = { ejercicio ->
                val intent = Intent(this, DetailActivity::class.java).apply {
                    putExtra(DetailActivity.EXTRA_ID, ejercicio.id)
                    putExtra(DetailActivity.EXTRA_NOMBRE, ejercicio.nombre)
                    putExtra(DetailActivity.EXTRA_GRUPO, ejercicio.grupo)
                    putExtra(DetailActivity.EXTRA_SERIES, ejercicio.series)
                    putExtra(DetailActivity.EXTRA_DESCANSO, ejercicio.descanso)
                }
                startActivity(intent)
            },
            onIncrementClick = { ejercicio, posicion ->
                // Cambia el numero en pantalla y despues en Firestore
                adapter.notifyItemChanged(posicion)
                guardarSeries(ejercicio)
            }
        )

        rvEjercicios.adapter = adapter
    }

    // onResume corre al entrar y tambien al volver del formulario o del Detalle,
    // por eso la lista siempre muestra lo ultimo que hay en Firestore
    override fun onResume() {
        super.onResume()
        leerEjercicios()
    }

    // Ruta de los ejercicios de la cuenta con la sesion abierta: usuarios / UID / ejercicios
    private fun coleccionEjercicios(): CollectionReference {
        val uid = auth.currentUser!!.uid
        return db.collection("usuarios").document(uid).collection("ejercicios")
    }

    // Lee los ejercicios ordenados por nombre y arma cada objeto a mano
    private fun leerEjercicios() {
        coleccionEjercicios()
            .orderBy("nombre")
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    listaEjercicios.clear()
                    for (documento in task.result) {
                        // Firestore entrega los numeros como Long. Si falta el campo, queda en 0
                        val series = documento.getLong("series") ?: 0L
                        listaEjercicios.add(
                            Ejercicio(
                                id = documento.id,
                                nombre = documento.getString("nombre") ?: "",
                                grupo = documento.getString("grupo") ?: "",
                                series = series.toInt(),
                                descanso = documento.getString("descanso") ?: ""
                            )
                        )
                    }
                    actualizarLista()
                } else {
                    Toast.makeText(
                        this,
                        "Error al leer los ejercicios: ${task.exception?.localizedMessage}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    // Guarda el numero de series en el documento de esa fila
    private fun guardarSeries(ejercicio: Ejercicio) {
        coleccionEjercicios().document(ejercicio.id)
            .update("series", ejercicio.series)
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Toast.makeText(
                        this,
                        "Error al guardar la serie: ${task.exception?.localizedMessage}",
                        Toast.LENGTH_SHORT
                    ).show()
                    // Volvemos a leer para mostrar el numero que si esta guardado
                    leerEjercicios()
                }
            }
    }

    // Muestra la lista, o el mensaje de lista vacia si no hay ejercicios
    private fun actualizarLista() {
        adapter.notifyDataSetChanged()
        if (listaEjercicios.isEmpty()) {
            txtListaVacia.visibility = View.VISIBLE
            // INVISIBLE y no GONE: conserva su espacio y el boton Agregar sigue abajo
            rvEjercicios.visibility = View.INVISIBLE
        } else {
            txtListaVacia.visibility = View.GONE
            rvEjercicios.visibility = View.VISIBLE
        }
    }

    // Funcion vinculada mediante android:onClick en el XML para el boton IA
    fun onAbrirIAClick(view: View) {
        val intent = Intent(this, IaActivity::class.java)
        startActivity(intent)
    }

    // Funcion vinculada mediante android:onClick en el XML para el boton Agregar
    fun onAgregarClick(view: View) {
        val intent = Intent(this, AddActivity::class.java)
        startActivity(intent)
    }

    // Funcion vinculada mediante android:onClick en el XML para la X / Cerrar sesion
    fun onCerrarSesionClick(view: View) {
        auth.signOut()
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}

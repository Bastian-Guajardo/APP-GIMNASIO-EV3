package com.example.migym

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

class ListActivity : AppCompatActivity() {

    private lateinit var rvEjercicios: RecyclerView
    private lateinit var txtListaVacia: TextView
    private lateinit var btnAbrirIA: Button
    private lateinit var btnNuevaRutina: Button
    private lateinit var btnCerrarSesion: Button

    private lateinit var adapter: EjercicioAdapter
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list)

        auth = FirebaseAuth.getInstance()

        // Enlazamos las vistas del layout con findViewById
        rvEjercicios = findViewById(R.id.rvEjercicios)
        txtListaVacia = findViewById(R.id.txtListaVacia)
        btnAbrirIA = findViewById(R.id.btnAbrirIA)
        btnNuevaRutina = findViewById(R.id.btnNuevaRutina)
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion)

        // Configurar RecyclerView
        rvEjercicios.layoutManager = LinearLayoutManager(this)

        adapter = EjercicioAdapter(
            listaEjercicios = MisEjercicios.lista,
            onItemClick = { ejercicio ->
                val intent = Intent(this, DetailActivity::class.java).apply {
                    putExtra(DetailActivity.EXTRA_NOMBRE, ejercicio.nombre)
                    putExtra(DetailActivity.EXTRA_GRUPO, ejercicio.grupo)
                    putExtra(DetailActivity.EXTRA_SERIES, ejercicio.series)
                    putExtra(DetailActivity.EXTRA_DESCANSO, ejercicio.descanso)
                }
                startActivity(intent)
            },
            onIncrementClick = { ejercicio, posicion ->
                adapter.notifyItemChanged(posicion)
            }
        )

        rvEjercicios.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        actualizarLista()
    }

    private fun actualizarLista() {
        if (MisEjercicios.lista.isEmpty()) {
            txtListaVacia.visibility = View.VISIBLE
            rvEjercicios.visibility = View.GONE
        } else {
            txtListaVacia.visibility = View.GONE
            rvEjercicios.visibility = View.VISIBLE
            adapter.notifyDataSetChanged()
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

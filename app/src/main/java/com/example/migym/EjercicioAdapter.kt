package com.example.migym

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EjercicioAdapter(
    private val listaEjercicios: MutableList<Ejercicio>,
    private val onItemClick: (Ejercicio) -> Unit,
    private val onIncrementClick: (Ejercicio, Int) -> Unit
) : RecyclerView.Adapter<EjercicioAdapter.EjercicioViewHolder>() {

    class EjercicioViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtNombre: TextView = itemView.findViewById(R.id.txtNombreEjercicio)
        val txtInfo: TextView = itemView.findViewById(R.id.txtInfoEjercicio)
        val btnAccion: Button = itemView.findViewById(R.id.btnAccionEjercicio)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EjercicioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ejercicio, parent, false)
        return EjercicioViewHolder(view)
    }

    override fun onBindViewHolder(holder: EjercicioViewHolder, position: Int) {
        val ejercicio = listaEjercicios[position]
        holder.txtNombre.text = ejercicio.nombre
        // Los textos salen de strings.xml y no escritos a mano en el codigo
        val contexto = holder.itemView.context
        holder.txtInfo.text = contexto.getString(
            R.string.fila_grupo_series, ejercicio.grupo, ejercicio.series
        )
        holder.btnAccion.text = contexto.getString(R.string.btn_mas_serie)

        // La fila completa se programa con setOnClickListener.
        // Se usa bindingAdapterPosition y no el parametro position, porque el
        // position del onBind queda fijo dentro del lambda y si la lista cambia
        // apuntaria a la fila equivocada.
        holder.itemView.setOnClickListener {
            val posicion = holder.bindingAdapterPosition
            if (posicion == RecyclerView.NO_POSITION) return@setOnClickListener

            onItemClick(listaEjercicios[posicion])
        }

        // El boton de la fila se programa con setOnClickListener
        holder.btnAccion.setOnClickListener {
            val posicion = holder.bindingAdapterPosition
            if (posicion == RecyclerView.NO_POSITION) return@setOnClickListener

            val ejercicioTocado = listaEjercicios[posicion]
            ejercicioTocado.series += 1

            // No se escribe el texto a mano: la Lista llama a notifyItemChanged
            // y onBindViewHolder vuelve a dibujar la fila con el valor nuevo.
            onIncrementClick(ejercicioTocado, posicion)
        }
    }

    override fun getItemCount(): Int = listaEjercicios.size
}

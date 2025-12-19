package com.hydroplant.app.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.hydroplant.app.R
import com.hydroplant.app.data.model.TipGuia

class GuiaAdapter(
    private val lista: List<TipGuia>,
    private val onTipClick: (TipGuia) -> Unit // Callback para el click
) : RecyclerView.Adapter<GuiaAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titulo: TextView = view.findViewById(R.id.tvTituloGuia)
        val descripcion: TextView = view.findViewById(R.id.tvDescripcionGuia)
        val categoria: TextView = view.findViewById(R.id.tvCategoriaGuia)
        val icono: ImageView = view.findViewById(R.id.ivIconoGuia)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_guia, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val tip = lista[position]
        holder.titulo.text = tip.titulo
        holder.descripcion.text = tip.descripcion
        holder.categoria.text = tip.categoria
        holder.icono.setImageResource(tip.iconoResId)

        // Configurar el click en toda la tarjeta
        holder.itemView.setOnClickListener {
            onTipClick(tip)
        }
    }

    override fun getItemCount() = lista.size
}
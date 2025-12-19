package com.hydroplant.app.ui.adapter

import android.graphics.BitmapFactory
import android.graphics.Color
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.AnimationSet
import android.view.animation.TranslateAnimation
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.hydroplant.app.R
import com.hydroplant.app.data.model.Cultivo

class CultivoAdapter(
    private var lista: List<Cultivo> = emptyList(),
    private val onClick: (Cultivo) -> Unit
) : RecyclerView.Adapter<CultivoAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvNombreCultivo)
        val tvEstado: TextView = view.findViewById(R.id.tvEstadoCultivo)
        val tvDetalle: TextView = view.findViewById(R.id.tvDetalle)
        val ivFoto: ImageView = view.findViewById(R.id.ivCultivoFoto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cultivo, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = lista[position]

        // --- ANIMACIÓN MEJORADA (Fade In + Slide Up) ---
        // Da un efecto de "cascada" más elegante al cargar la lista
        setEnterAnimation(holder.itemView)
        // -----------------------------------------------

        holder.tvNombre.text = item.nombre

        // Carga de imagen con manejo de errores
        if (!item.imagenBase64.isNullOrEmpty()) {
            try {
                val decodedByte = Base64.decode(item.imagenBase64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(decodedByte, 0, decodedByte.size)
                holder.ivFoto.setImageBitmap(bitmap)
                // Opcional: Si quisieras redondear la imagen por código, podrías hacerlo aquí
                // pero requiere lógica extra de Bitmap. Por ahora el CardView ayuda.
            } catch (e: Exception) {
                holder.ivFoto.setImageResource(android.R.drawable.ic_menu_camera)
            }
        } else {
            holder.ivFoto.setImageResource(android.R.drawable.ic_menu_camera)
        }

        // --- MEJORA VISUAL: ICONOS DE ESTADO ---
        if (item.isSynced) {
            holder.tvEstado.text = "Sincronizado"
            holder.tvEstado.setTextColor(Color.parseColor("#388E3C")) // Verde más oscuro/profesional
            // Agrega un icono de "check" o similar del sistema a la izquierda del texto
            holder.tvEstado.setCompoundDrawablesRelativeWithIntrinsicBounds(android.R.drawable.presence_online, 0, 0, 0)
        } else {
            holder.tvEstado.text = "Pendiente de subir"
            holder.tvEstado.setTextColor(Color.parseColor("#F57C00")) // Naranja oscuro
            // Agrega un icono de "alerta" o sync a la izquierda
            holder.tvEstado.setCompoundDrawablesRelativeWithIntrinsicBounds(android.R.drawable.stat_notify_sync, 0, 0, 0)
        }
        // Ajustar el padding entre el icono y el texto
        holder.tvEstado.compoundDrawablePadding = 8

        holder.tvDetalle.text = "${item.tipo} • Cantidad: ${item.cantidad}"
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = lista.size

    fun actualizarLista(nuevaLista: List<Cultivo>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }

    // Función auxiliar mejorada: Combina Fade con Movimiento
    private fun setEnterAnimation(view: View) {
        val animationSet = AnimationSet(true)

        // 1. Moverse de abajo hacia arriba (Slide Up)
        val translateAnim = TranslateAnimation(
            TranslateAnimation.RELATIVE_TO_SELF, 0.0f,
            TranslateAnimation.RELATIVE_TO_SELF, 0.0f,
            TranslateAnimation.RELATIVE_TO_SELF, 0.5f, // Empieza más abajo
            TranslateAnimation.RELATIVE_TO_SELF, 0.0f  // Termina en su lugar
        )
        translateAnim.duration = 400

        // 2. Aparecer (Fade In)
        val alphaAnim = AlphaAnimation(0.0f, 1.0f)
        alphaAnim.duration = 400

        animationSet.addAnimation(translateAnim)
        animationSet.addAnimation(alphaAnim)

        view.startAnimation(animationSet)
    }
}
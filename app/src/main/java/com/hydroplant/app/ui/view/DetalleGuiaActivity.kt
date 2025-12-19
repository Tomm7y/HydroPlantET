package com.hydroplant.app.ui.view

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.hydroplant.app.R
import com.hydroplant.app.data.model.TipGuia

class DetalleGuiaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_guia)

        // Referencias
        val ivIcono = findViewById<ImageView>(R.id.ivDetalleIcono)
        val tvCategoria = findViewById<TextView>(R.id.tvDetalleCategoria)
        val tvTitulo = findViewById<TextView>(R.id.tvDetalleTitulo)
        val tvContenido = findViewById<TextView>(R.id.tvDetalleContenido)

        // Recibir datos
        val tip = intent.getSerializableExtra("TIP_EXTRA") as? TipGuia

        if (tip != null) {
            ivIcono.setImageResource(tip.iconoResId)
            tvCategoria.text = tip.categoria.uppercase()
            tvTitulo.text = tip.titulo

            // Usamos el contenido largo si existe, si no, la descripción
            tvContenido.text = if (tip.contenido.isNotEmpty()) tip.contenido else tip.descripcion
        }
    }
}
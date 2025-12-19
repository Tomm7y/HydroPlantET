package com.hydroplant.app.ui.view

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hydroplant.app.R
import com.hydroplant.app.data.model.Cultivo
import com.hydroplant.app.ui.adapter.CultivoAdapter
import com.hydroplant.app.ui.viewmodel.MainViewModel

class CultivosFragment : Fragment(R.layout.fragment_cultivos) {

    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: CultivoAdapter
    private var listaActual: List<Cultivo> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        val context = requireContext()
        val prefs = context.getSharedPreferences("HydroPrefs", Context.MODE_PRIVATE)
        val userId = prefs.getLong("USER_ID", 0)
        val role = prefs.getString("ROLE", "INVITADO")

        val tvClima = view.findViewById<TextView>(R.id.tvWeather)
        val fab = view.findViewById<View>(R.id.fabAdd)
        val recycler = view.findViewById<RecyclerView>(R.id.rvCultivos)

        tvClima.setCompoundDrawablesRelativeWithIntrinsicBounds(android.R.drawable.ic_menu_mylocation, 0, 0, 0)
        tvClima.setOnClickListener { mostrarDialogoCambiarCiudad() }

        // CAMBIO: El click ya no edita, solo da una pista al usuario
        adapter = CultivoAdapter {
            Toast.makeText(context, "Desliza a la derecha → para editar o izquierda ← para eliminar", Toast.LENGTH_LONG).show()
        }
        recycler.layoutManager = LinearLayoutManager(context)
        recycler.adapter = adapter

        // --- SWIPE BIDIRECCIONAL (Izquierda: Borrar / Derecha: Editar) ---
        val swipeHandler = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

            private val deleteBackground = ColorDrawable(Color.RED)
            private val editBackground = ColorDrawable(Color.parseColor("#2196F3")) // Azul para editar
            private val deleteIcon = ContextCompat.getDrawable(context, android.R.drawable.ic_menu_delete)
            private val editIcon = ContextCompat.getDrawable(context, android.R.drawable.ic_menu_edit)

            override fun onMove(r: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false

            // Acción al completar el deslizamiento
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                if (position !in listaActual.indices) return

                val cultivo = listaActual[position]

                if (direction == ItemTouchHelper.LEFT) {
                    // --- BORRAR (Izquierda) ---
                    AlertDialog.Builder(context)
                        .setTitle("Eliminar Cultivo")
                        .setMessage("¿Estás seguro de borrar definitivamente a '${cultivo.nombre}'?")
                        .setIcon(android.R.drawable.ic_menu_delete)
                        .setPositiveButton("Borrar") { _, _ ->
                            viewModel.eliminarCultivo(cultivo)
                            Toast.makeText(context, "Eliminado correctamente", Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("Cancelar") { _, _ ->
                            adapter.notifyItemChanged(position) // Restaurar vista
                        }
                        .setOnCancelListener { adapter.notifyItemChanged(position) }
                        .show()

                } else {
                    // --- EDITAR (Derecha) ---
                    // Restauramos la vista para que no se quede deslizada
                    adapter.notifyItemChanged(position)

                    // Abrimos el formulario en modo edición
                    val intent = Intent(context, FormActivity::class.java)
                    intent.putExtra("CULTIVO_EXTRA", cultivo)
                    startActivity(intent)
                }
            }

            // Dibujado visual diferenciado según dirección
            override fun onChildDraw(
                c: Canvas, recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder,
                dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView

                if (dX > 0) {
                    // --- DESLIZANDO A LA DERECHA (EDITAR) ---
                    // Fondo Azul
                    editBackground.setBounds(
                        itemView.left,
                        itemView.top,
                        itemView.left + dX.toInt(),
                        itemView.bottom
                    )
                    editBackground.draw(c)

                    // Ícono Lápiz (Alineado a la izquierda)
                    editIcon?.let {
                        val margin = (itemView.height - it.intrinsicHeight) / 2
                        val iconTop = itemView.top + margin
                        val iconBottom = iconTop + it.intrinsicHeight
                        val iconLeft = itemView.left + margin
                        val iconRight = itemView.left + margin + it.intrinsicWidth

                        it.setBounds(iconLeft, iconTop, iconRight, iconBottom)
                        it.setTint(Color.WHITE)
                        it.draw(c)
                    }

                } else if (dX < 0) {
                    // --- DESLIZANDO A LA IZQUIERDA (BORRAR) ---
                    // Fondo Rojo
                    deleteBackground.setBounds(
                        itemView.right + dX.toInt(),
                        itemView.top,
                        itemView.right,
                        itemView.bottom
                    )
                    deleteBackground.draw(c)

                    // Ícono Basura (Alineado a la derecha)
                    deleteIcon?.let {
                        val margin = (itemView.height - it.intrinsicHeight) / 2
                        val iconTop = itemView.top + margin
                        val iconBottom = iconTop + it.intrinsicHeight
                        val iconLeft = itemView.right - margin - it.intrinsicWidth
                        val iconRight = itemView.right - margin

                        it.setBounds(iconLeft, iconTop, iconRight, iconBottom)
                        it.setTint(Color.WHITE)
                        it.draw(c)
                    }
                }

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }
        ItemTouchHelper(swipeHandler).attachToRecyclerView(recycler)
        // -----------------------------------------------------------

        fab.visibility = View.VISIBLE
        fab.setOnClickListener { startActivity(Intent(context, FormActivity::class.java)) }

        viewModel.cargarClima()

        if (userId != 0L) {
            viewModel.cargarDatos(userId)
        }

        viewModel.cultivos.observe(viewLifecycleOwner) { lista ->
            listaActual = lista
            adapter.actualizarLista(lista)
        }

        viewModel.clima.observe(viewLifecycleOwner) { temp -> tvClima.text = temp }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()
        val prefs = requireContext().getSharedPreferences("HydroPrefs", Context.MODE_PRIVATE)
        val userId = prefs.getLong("USER_ID", 0)
        if (userId != 0L) viewModel.cargarDatos(userId)
    }

    private fun mostrarDialogoCambiarCiudad() {
        val ciudades = arrayOf("Santiago", "Valparaíso", "Concepción", "La Serena", "Temuco", "Antofagasta")
        val coordenadas = arrayOf(
            Pair(-33.4489, -70.6693),
            Pair(-33.0472, -71.6127),
            Pair(-36.8201, -73.0444),
            Pair(-29.9027, -71.2520),
            Pair(-38.7359, -72.5904),
            Pair(-23.6509, -70.3975)
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Cambiar Ubicación")
            .setItems(ciudades) { _, which ->
                viewModel.cargarClima(coordenadas[which].first, coordenadas[which].second, ciudades[which])
            }
            .show()
    }
}
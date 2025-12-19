package com.hydroplant.app.ui.view

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hydroplant.app.R
import com.hydroplant.app.data.model.TipGuia
import com.hydroplant.app.ui.adapter.GuiaAdapter

class GuiaFragment : Fragment(R.layout.fragment_guia) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val context = requireContext()
        val recycler = view.findViewById<RecyclerView>(R.id.rvGuia)
        recycler.layoutManager = LinearLayoutManager(context)

        // Recuperar el Rol para validar acceso
        val prefs = context.getSharedPreferences("HydroPrefs", Context.MODE_PRIVATE)
        val role = prefs.getString("ROLE", "INVITADO") ?: "INVITADO"

        // CONTENIDO EDUCATIVO DETALLADO
        val tips = listOf(
            TipGuia(
                "Calendario: Tomates",
                "Siembra en semilleros protegidos en Agosto. Trasplanta en Octubre.",
                "🍅 EL CULTIVO DEL TOMATE\n\n" +
                        "1. SIEMBRA:\nComienza en semilleros protegidos (interior o invernadero) a finales de invierno (Agosto/Septiembre). Necesitan calor para germinar.\n\n" +
                        "2. TRASPLANTE:\nCuando la planta tenga unos 15cm y haya pasado el riesgo de heladas (Octubre/Noviembre), pásala a tierra. Entierra parte del tallo para generar más raíces.\n\n" +
                        "3. CUIDADOS:\nRequiere mucho sol (6-8 horas) y riego regular pero sin mojar las hojas para evitar hongos. Necesita tutores (palos) para crecer recta.",
                "Siembra",
                android.R.drawable.ic_menu_my_calendar
            ),
            TipGuia(
                "Insecticida Casero",
                "Agua con ajo hervido funciona genial contra pulgones.",
                "🧪 INSECTICIDA DE AJO (APICHI)\n\n" +
                        "Este remedio es excelente para repeler pulgones, mosca blanca y ácaros de forma ecológica.\n\n" +
                        "INGREDIENTES:\n- 5 dientes de ajo\n- 1 litro de agua\n\n" +
                        "PREPARACIÓN:\n1. Tritura los ajos y déjalos macerar en medio litro de agua por 24 horas tapado.\n" +
                        "2. Hierve la mezcla durante 20 minutos a fuego lento.\n" +
                        "3. Deja enfriar, cuela y añade el otro medio litro de agua.\n\n" +
                        "USO:\nPulveriza sobre las hojas (haz y envés) al atardecer durante 3 días seguidos.",
                "Orgánico",
                android.R.drawable.ic_menu_agenda
            ),
            TipGuia(
                "Riego Eficiente",
                "Riega siempre al atardecer para evitar evaporación.",
                "💧 CLAVES DEL RIEGO\n\n" +
                        "El riego es el factor más crítico en el éxito de tu huerto. Aquí tienes las reglas de oro:\n\n" +
                        "- CUÁNDO: Riega al amanecer o al atardecer. Nunca a pleno sol, ya que el agua se evapora rápido y las gotas pueden hacer efecto lupa quemando las hojas.\n\n" +
                        "- CÓMO: Riega la tierra, no la planta. Evita mojar el follaje para prevenir enfermedades fúngicas como el oídio.\n\n" +
                        "- CUÁNTO: Es mejor un riego profundo y menos frecuente que riegos superficiales diarios. Esto fomenta raíces profundas.",
                "Cuidados",
                android.R.drawable.ic_menu_compass
            ),
            TipGuia(
                "Compost Casero",
                "Mezcla restos de frutas con hojas secas.",
                "♻️ TU PROPIA TIERRA FÉRTIL\n\n" +
                        "Hacer compost reduce tu basura y alimenta tus plantas gratis.\n\n" +
                        "LA REGLA DEL SÁNDWICH (Capas):\n" +
                        "1. MATERIA MARRÓN (Seca): Hojas secas, cartón sin tinta, ramas, aserrín. Aporta Carbono.\n" +
                        "2. MATERIA VERDE (Húmeda): Restos de frutas, verduras, café, césped cortado. Aporta Nitrógeno.\n\n" +
                        "Mantén la pila húmeda como una esponja escurrida y voltéala cada 2 semanas para oxigenar.",
                "Orgánico",
                android.R.drawable.ic_menu_delete
            )
        )

        // Pasamos el listener del click con la validación de seguridad
        recycler.adapter = GuiaAdapter(tips) { tipSeleccionado ->

            // REGLA DE NEGOCIO: Bloquear acceso a invitados
            if (role == "INVITADO") {
                AlertDialog.Builder(context)
                    .setTitle("Acceso Restringido 🔒")
                    .setMessage("Para ver las guías completas y convertirte en un experto jardinero, necesitas una cuenta registrada.\n\nEl modo invitado tiene acceso limitado.")
                    .setIcon(android.R.drawable.ic_lock_lock)
                    .setPositiveButton("Entendido", null)
                    .show()
            } else {
                // Si es usuario registrado, permitir acceso
                val intent = Intent(context, DetalleGuiaActivity::class.java)
                intent.putExtra("TIP_EXTRA", tipSeleccionado)
                startActivity(intent)
            }
        }
    }
}
package com.hydroplant.app.ui.view

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.hydroplant.app.R
import com.hydroplant.app.data.model.LoginRequest
import com.hydroplant.app.data.model.RoleRequest
import com.hydroplant.app.data.remote.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PerfilFragment : Fragment(R.layout.fragment_perfil) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvUsername = view.findViewById<TextView>(R.id.tvUsernamePerfil)
        val tvRol = view.findViewById<TextView>(R.id.tvRolPerfil)
        val ivIcon = view.findViewById<ImageView>(R.id.ivPerfilIcon)

        val btnUpgrade = view.findViewById<Button>(R.id.btnUpgrade)
        val btnChangePass = view.findViewById<Button>(R.id.btnChangePass)
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)

        val prefs = requireContext().getSharedPreferences("HydroPrefs", Context.MODE_PRIVATE)
        val username = prefs.getString("USERNAME", "Usuario")
        val rol = prefs.getString("ROLE", "INVITADO") // Aseguramos que el default sea INVITADO si es nulo

        tvUsername.text = username
        tvRol.text = "Rol: $rol"

        // --- LÓGICA DE VISIBILIDAD SEGÚN ROL ---

        if (rol == "INVITADO") {
            // CORRECCIÓN: Ocultar botón de contraseña para invitados
            btnChangePass.visibility = View.GONE
        }
        else if (rol == "BASICO") {
            btnUpgrade.visibility = View.VISIBLE
            btnUpgrade.setOnClickListener {
                mostrarDialogoPago()
            }
        }
        else if (rol == "PREMIUM") {
            ivIcon.setColorFilter(android.graphics.Color.parseColor("#FF9800"))
        }

        // ---------------------------------------

        btnChangePass.setOnClickListener {
            mostrarDialogoCambioPass(username ?: "")
        }

        btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Cerrar Sesión")
                .setMessage("¿Estás seguro que deseas salir?")
                .setPositiveButton("Salir") { _, _ ->
                    prefs.edit().clear().apply()
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun mostrarDialogoPago() {
        AlertDialog.Builder(requireContext())
            .setTitle("Mejorar a Premium ⭐")
            .setMessage("Obtén capacidad para 25 plantas y soporte prioritario por solo $4.990.\n\n¿Deseas procesar el pago ahora?")
            .setIcon(android.R.drawable.ic_dialog_info)
            .setPositiveButton("Pagar y Mejorar") { _, _ ->
                simularTransaccion()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun simularTransaccion() {
        val btnUpgrade = view?.findViewById<Button>(R.id.btnUpgrade)
        btnUpgrade?.isEnabled = false
        btnUpgrade?.text = "Procesando pago..."

        Toast.makeText(context, "Conectando con pasarela de pago...", Toast.LENGTH_SHORT).show()

        val context = requireContext()
        val prefs = context.getSharedPreferences("HydroPrefs", Context.MODE_PRIVATE)
        val userId = prefs.getLong("USER_ID", -1)

        CoroutineScope(Dispatchers.Main).launch {
            delay(2000)

            try {
                withContext(Dispatchers.IO) {
                    RetrofitClient.instance.actualizarRol(userId, RoleRequest("PREMIUM"))
                }

                prefs.edit().putString("ROLE", "PREMIUM").apply()

                val tvRol = view?.findViewById<TextView>(R.id.tvRolPerfil)
                val ivIcon = view?.findViewById<ImageView>(R.id.ivPerfilIcon)

                tvRol?.text = "Rol: PREMIUM"
                ivIcon?.setColorFilter(android.graphics.Color.parseColor("#FF9800"))
                btnUpgrade?.visibility = View.GONE

                AlertDialog.Builder(context)
                    .setTitle("¡Felicidades!")
                    .setMessage("Tu cuenta ha sido mejorada a PREMIUM.\nAhora puedes guardar hasta 25 plantas.")
                    .setPositiveButton("Genial", null)
                    .show()

            } catch (e: Exception) {
                btnUpgrade?.isEnabled = true
                btnUpgrade?.text = "Mejorar a Premium ⭐"
                Toast.makeText(context, "Error al actualizar en el servidor: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun mostrarDialogoCambioPass(usuario: String) {
        val inputNewPass = EditText(requireContext())
        inputNewPass.hint = "Nueva Contraseña"
        inputNewPass.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD

        AlertDialog.Builder(requireContext())
            .setTitle("Cambiar Contraseña")
            .setView(inputNewPass)
            .setPositiveButton("Actualizar") { _, _ ->
                val nuevaPass = inputNewPass.text.toString()

                if (nuevaPass.isNotEmpty()) {
                    if (nuevaPass.length < 8) {
                        Toast.makeText(context, "Mínimo 8 caracteres", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }
                    if (!nuevaPass.any { it.isDigit() }) {
                        Toast.makeText(context, "Debe tener un número", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    actualizarPassword(usuario, nuevaPass)
                } else {
                    Toast.makeText(context, "La contraseña no puede estar vacía", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun actualizarPassword(usuario: String, nuevaPass: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                RetrofitClient.instance.actualizarPassword(LoginRequest(usuario, nuevaPass))
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Contraseña actualizada exitosamente", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error al actualizar: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
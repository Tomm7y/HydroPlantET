package com.hydroplant.app.ui.view

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.hydroplant.app.R
import com.hydroplant.app.ui.viewmodel.LoginViewModel

class LoginActivity : AppCompatActivity() {

    // Usamos el ViewModel
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 0. VERIFICAR SESIÓN (Se mantiene igual)
        val prefs = getSharedPreferences("HydroPrefs", Context.MODE_PRIVATE)
        if (prefs.getLong("USER_ID", 0) != 0L) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        val etUser = findViewById<EditText>(R.id.etUsername)
        val etPass = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.btnRegister)
        val tvForgot = findViewById<TextView>(R.id.tvForgotPassword)
        val btnGuest = findViewById<Button>(R.id.btnGuest)

        // --- OBSERVADORES (Respuestas del ViewModel) ---

        // 1. Resultado del LOGIN
        viewModel.loginResult.observe(this) { result ->
            btnLogin.isEnabled = true
            btnLogin.text = "Iniciar Sesión"

            result.onSuccess { response ->
                prefs.edit()
                    .putLong("USER_ID", response.id)
                    .putString("USERNAME", response.username)
                    .putString("ROLE", response.rol)
                    .apply()

                Toast.makeText(this, "¡Bienvenido ${response.username}!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }.onFailure {
                Toast.makeText(this, "Error: Credenciales incorrectas o falla de red", Toast.LENGTH_LONG).show()
            }
        }

        // 2. Resultado del REGISTRO
        viewModel.registerResult.observe(this) { result ->
            result.onSuccess {
                Toast.makeText(this, "¡Cuenta creada! Inicia sesión.", Toast.LENGTH_LONG).show()
            }.onFailure { e ->
                if (e.message == "USER_EXISTS") {
                    AlertDialog.Builder(this)
                        .setTitle("Usuario no disponible")
                        .setMessage("El usuario ya existe.\nIntenta con otro.")
                        .setPositiveButton("OK", null)
                        .show()
                } else {
                    Toast.makeText(this, "Error al registrarse: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // 3. Errores de VALIDACIÓN
        viewModel.validationError.observe(this) { msg ->
            if (msg == "SUCCESS_RESET") {
                Toast.makeText(this, "¡Contraseña actualizada!", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                btnLogin.isEnabled = true
                btnLogin.text = "Iniciar Sesión"
            }
        }

        // --- LISTENERS ---

        btnLogin.setOnClickListener {
            btnLogin.isEnabled = false
            btnLogin.text = "Cargando..."
            viewModel.login(etUser.text.toString(), etPass.text.toString())
        }

        tvRegister.setOnClickListener {
            viewModel.register(etUser.text.toString(), etPass.text.toString())
        }

        tvForgot.setOnClickListener { mostrarDialogoRecuperacion() }

        btnGuest.setOnClickListener {
            prefs.edit()
                .putLong("USER_ID", -1L)
                .putString("USERNAME", "Invitado")
                .putString("ROLE", "INVITADO")
                .apply()
            Toast.makeText(this, "Modo Invitado Activado", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun mostrarDialogoRecuperacion() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Restablecer Contraseña")

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val inputUser = EditText(this); inputUser.hint = "Tu Usuario"; layout.addView(inputUser)
        val inputNewPass = EditText(this); inputNewPass.hint = "Nueva Contraseña"
        inputNewPass.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        layout.addView(inputNewPass)

        builder.setView(layout)
        builder.setPositiveButton("Cambiar") { _, _ ->
            // Usamos el ViewModel para resetear password
            viewModel.resetPassword(inputUser.text.toString(), inputNewPass.text.toString())
        }
        builder.setNegativeButton("Cancelar", null)
        builder.show()
    }
}
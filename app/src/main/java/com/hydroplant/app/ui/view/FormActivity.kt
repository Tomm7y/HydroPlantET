package com.hydroplant.app.ui.view

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.hydroplant.app.R
import com.hydroplant.app.data.model.Cultivo
import com.hydroplant.app.ui.viewmodel.MainViewModel
import java.io.ByteArrayOutputStream

class FormActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()
    private var imagenCapturadaBase64: String? = null
    private lateinit var ivFoto: ImageView
    private var cultivoAEditar: Cultivo? = null

    // --- RECURSOS NATIVOS ---
    private val launcherCamara = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val bitmap = result.data?.extras?.get("data") as? Bitmap
            bitmap?.let { procesarBitmap(it) }
        }
    }
    private val launcherGaleria = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            try {
                val bitmapOriginal = if (Build.VERSION.SDK_INT >= 28) {
                    val source = ImageDecoder.createSource(this.contentResolver, it)
                    ImageDecoder.decodeBitmap(source)
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(this.contentResolver, it)
                }
                val bitmapRedimensionado = redimensionarBitmap(bitmapOriginal, 800)
                procesarBitmap(bitmapRedimensionado)
            } catch (e: Exception) {}
        }
    }
    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) abrirCamara()
    }
    private val requestGalleryPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) launcherGaleria.launch("image/*")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form)

        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etCantidad = findViewById<EditText>(R.id.etCantidad)

        // Referencias al nuevo Selector de Tipo
        val rgTipo = findViewById<RadioGroup>(R.id.rgTipo)
        val rbFruta = findViewById<RadioButton>(R.id.rbFruta)
        val rbVerdura = findViewById<RadioButton>(R.id.rbVerdura)

        val btnGuardar = findViewById<Button>(R.id.btnGuardar)
        val btnCamara = findViewById<Button>(R.id.btnCamara)
        val btnGaleria = findViewById<Button>(R.id.btnGaleria)
        ivFoto = findViewById(R.id.ivFoto)

        // Rellenar datos si estamos EDITANDO
        cultivoAEditar = intent.getSerializableExtra("CULTIVO_EXTRA") as? Cultivo
        if (cultivoAEditar != null) {
            etNombre.setText(cultivoAEditar!!.nombre)
            etCantidad.setText(cultivoAEditar!!.cantidad.toString())

            // Seleccionar el radio button correcto
            if (cultivoAEditar!!.tipo.equals("Fruta", ignoreCase = true)) {
                rbFruta.isChecked = true
            } else {
                rbVerdura.isChecked = true
            }

            if (!cultivoAEditar!!.imagenBase64.isNullOrEmpty()) {
                imagenCapturadaBase64 = cultivoAEditar!!.imagenBase64
                mostrarImagenDesdeBase64(imagenCapturadaBase64!!, ivFoto)
            }
            btnGuardar.text = "Actualizar Cultivo"
        }

        val prefs = getSharedPreferences("HydroPrefs", Context.MODE_PRIVATE)
        val userId = prefs.getLong("USER_ID", 1)

        // Listeners Botones
        btnCamara.setOnClickListener { verificarPermisosYAbrirCamara() }
        btnGaleria.setOnClickListener { verificarPermisosYAbrirGaleria() }

        // --- VALIDACIÓN Y GUARDADO ---
        btnGuardar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val cantidadStr = etCantidad.text.toString().trim()

            // 1. Obtener tipo seleccionado
            val selectedId = rgTipo.checkedRadioButtonId
            val tipoSeleccionado = if (selectedId == R.id.rbFruta) "Fruta" else if (selectedId == R.id.rbVerdura) "Verdura" else ""

            // 2. Validar NOMBRE (No vacío y sin números)
            if (nombre.isEmpty()) {
                etNombre.error = "El nombre es obligatorio"
                return@setOnClickListener
            }
            if (nombre.any { it.isDigit() }) {
                etNombre.error = "El nombre no puede contener números"
                return@setOnClickListener
            }

            // 3. Validar CANTIDAD (No vacía y mayor a 0)
            val cantidad = cantidadStr.toIntOrNull() ?: 0
            if (cantidad < 1) {
                etCantidad.error = "La cantidad debe ser mínimo 1"
                return@setOnClickListener
            }

            // 4. Validar TIPO (Debe haber uno seleccionado)
            if (tipoSeleccionado.isEmpty()) {
                Toast.makeText(this, "Selecciona el tipo (Fruta o Verdura)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Si pasa todas las validaciones, procedemos
            if (cultivoAEditar != null) {
                val actualizado = cultivoAEditar!!.copy(
                    nombre = nombre, tipo = tipoSeleccionado, cantidad = cantidad,
                    imagenBase64 = imagenCapturadaBase64, isSynced = false
                )
                viewModel.actualizarCultivo(actualizado)
                Toast.makeText(this, "Actualizado correctamente", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                val nuevo = Cultivo(
                    nombre = nombre, tipo = tipoSeleccionado, cantidad = cantidad,
                    notas = "Creado en App", imagenBase64 = imagenCapturadaBase64,
                    usuarioId = userId, isSynced = false
                )

                viewModel.agregarCultivo(nuevo) {
                    Toast.makeText(this, "Guardado correctamente", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }

        viewModel.error.observe(this) { mensaje ->
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        }
    }

    // Funciones auxiliares (Sin cambios)
    private fun verificarPermisosYAbrirCamara() { if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) abrirCamara() else requestPermissionLauncher.launch(Manifest.permission.CAMERA) }
    private fun abrirCamara() { try { launcherCamara.launch(Intent(MediaStore.ACTION_IMAGE_CAPTURE)) } catch (e: Exception) {} }
    private fun verificarPermisosYAbrirGaleria() {
        val perm = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES else Manifest.permission.READ_EXTERNAL_STORAGE
        if (ContextCompat.checkSelfPermission(this, perm) == PackageManager.PERMISSION_GRANTED) launcherGaleria.launch("image/*") else requestGalleryPermissionLauncher.launch(perm)
    }
    private fun procesarBitmap(bitmap: Bitmap) { ivFoto.setImageBitmap(bitmap); imagenCapturadaBase64 = bitmapToBase64(bitmap) }
    private fun bitmapToBase64(bitmap: Bitmap): String { val s = ByteArrayOutputStream(); bitmap.compress(Bitmap.CompressFormat.JPEG, 70, s); return Base64.encodeToString(s.toByteArray(), Base64.DEFAULT) }
    private fun mostrarImagenDesdeBase64(base64: String, iv: ImageView) { try { val b = Base64.decode(base64, Base64.DEFAULT); iv.setImageBitmap(BitmapFactory.decodeByteArray(b, 0, b.size)) } catch (e: Exception) {} }
    private fun redimensionarBitmap(bitmap: Bitmap, max: Int): Bitmap { val ratio = bitmap.width.toFloat()/bitmap.height.toFloat(); val w = if(ratio>1) max else (max*ratio).toInt(); val h = if(ratio>1) (max/ratio).toInt() else max; return Bitmap.createScaledBitmap(bitmap, w, h, true) }
}
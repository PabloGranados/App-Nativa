package com.ipn.escom.gestorarchivos.ui.viewer

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.github.chrisbanes.photoview.PhotoView
import com.ipn.escom.gestorarchivos.R
import com.ipn.escom.gestorarchivos.databinding.ActivityImageViewerBinding
import java.io.File

/**
 * Actividad para visualizar imágenes
 * Soporta zoom, desplazamiento y rotación usando PhotoView
 * Formatos soportados: jpg, jpeg, png, gif, bmp, webp, svg
 */
class ImageViewerActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityImageViewerBinding
    private var filePath: String? = null
    private var fileName: String? = null
    private var currentRotation = 0f
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityImageViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Obtener datos del intent
        filePath = intent.getStringExtra(EXTRA_FILE_PATH)
        fileName = intent.getStringExtra(EXTRA_FILE_NAME)
        
        setupToolbar()
        setupImageView()
        setupControls()
        loadImage()
    }
    
    /**
     * Configurar la toolbar
     */
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        supportActionBar?.title = fileName ?: getString(R.string.image_viewer_title)
        
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }
    
    /**
     * Configurar el PhotoView
     */
    private fun setupImageView() {
        // Configurar PhotoView para zoom y pan
        binding.photoView.apply {
            // Habilitar zoom
            isZoomable = true
            
            // Configurar límites de zoom
            minimumScale = 0.1f
            maximumScale = 10.0f
            mediumScale = 2.0f
            
            // Configurar tipo de escala inicial
            scaleType = PhotoView.ScaleType.FIT_CENTER
        }
    }
    
    /**
     * Configurar controles de la imagen
     */
    private fun setupControls() {
        // Botón de rotación
        binding.btnRotate.setOnClickListener {
            rotateImage()
        }
        
        // Botón de zoom fit
        binding.btnZoomFit.setOnClickListener {
            binding.photoView.setScale(1.0f, true)
        }
        
        // Botón de información
        binding.btnInfo.setOnClickListener {
            showImageInfo()
        }
        
        // Ocultar controles al tocar la imagen
        binding.photoView.setOnPhotoTapListener { _, _, _ ->
            toggleControlsVisibility()
        }
    }
    
    /**
     * Cargar y mostrar la imagen
     */
    private fun loadImage() {
        val path = filePath
        if (path.isNullOrEmpty()) {
            showError("Ruta de archivo no válida")
            return
        }
        
        val file = File(path)
        if (!file.exists() || !file.canRead()) {
            showError("El archivo no existe o no se puede leer")
            return
        }
        
        // Mostrar indicador de carga
        binding.progressBar.visibility = android.view.View.VISIBLE
        
        // Cargar imagen con Glide
        Glide.with(this)
            .load(file)
            .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
            .error(R.drawable.ic_file) // Imagen de error
            .into(binding.photoView)
        
        // Ocultar indicador de carga después de un momento
        binding.photoView.post {
            binding.progressBar.visibility = android.view.View.GONE
            updateImageInfo(file)
        }
    }
    
    /**
     * Rotar la imagen 90 grados
     */
    private fun rotateImage() {
        currentRotation += 90f
        if (currentRotation >= 360f) {
            currentRotation = 0f
        }
        
        binding.photoView.animate()
            .rotation(currentRotation)
            .setDuration(300)
            .start()
    }
    
    /**
     * Alternar visibilidad de controles
     */
    private fun toggleControlsVisibility() {
        val isVisible = binding.controlsLayout.visibility == android.view.View.VISIBLE
        
        if (isVisible) {
            // Ocultar controles y toolbar
            binding.controlsLayout.animate()
                .alpha(0f)
                .setDuration(300)
                .withEndAction {
                    binding.controlsLayout.visibility = android.view.View.GONE
                }
            
            supportActionBar?.hide()
        } else {
            // Mostrar controles y toolbar
            binding.controlsLayout.visibility = android.view.View.VISIBLE
            binding.controlsLayout.animate()
                .alpha(1f)
                .setDuration(300)
            
            supportActionBar?.show()
        }
    }
    
    /**
     * Actualizar información de la imagen
     */
    private fun updateImageInfo(file: File) {
        val size = formatFileSize(file.length())
        val lastModified = java.text.SimpleDateFormat("dd MMM yyyy HH:mm", java.util.Locale.getDefault())
            .format(java.util.Date(file.lastModified()))
        
        binding.imageInfo.text = "$size • $lastModified"
    }
    
    /**
     * Mostrar información detallada de la imagen
     */
    private fun showImageInfo() {
        val file = File(filePath!!)
        val info = buildString {
            appendLine("Nombre: ${file.name}")
            appendLine("Tamaño: ${formatFileSize(file.length())}")
            appendLine("Ruta: ${file.absolutePath}")
            appendLine("Última modificación: ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(file.lastModified()))}")
        }
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Información de la imagen")
            .setMessage(info)
            .setPositiveButton("Aceptar", null)
            .show()
    }
    
    /**
     * Formatear el tamaño del archivo
     */
    private fun formatFileSize(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return "%.1f KB".format(kb)
        val mb = kb / 1024.0
        if (mb < 1024) return "%.1f MB".format(mb)
        val gb = mb / 1024.0
        return "%.1f GB".format(gb)
    }
    
    /**
     * Mostrar error
     */
    private fun showError(message: String) {
        binding.progressBar.visibility = android.view.View.GONE
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }
    
    /**
     * Manejar selección de elementos del menú
     */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    override fun onBackPressed() {
        // Restaurar rotación antes de salir
        binding.photoView.rotation = 0f
        super.onBackPressed()
    }
    
    companion object {
        const val EXTRA_FILE_PATH = "extra_file_path"
        const val EXTRA_FILE_NAME = "extra_file_name"
    }
}
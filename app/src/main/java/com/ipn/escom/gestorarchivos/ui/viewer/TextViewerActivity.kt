package com.ipn.escom.gestorarchivos.ui.viewer

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ipn.escom.gestorarchivos.R
import com.ipn.escom.gestorarchivos.databinding.ActivityTextViewerBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.InputStreamReader

/**
 * Actividad para visualizar archivos de texto
 * Soporta archivos .txt, .md, .log, .json, .xml, .csv, etc.
 */
class TextViewerActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityTextViewerBinding
    private var filePath: String? = null
    private var fileName: String? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityTextViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Obtener datos del intent
        filePath = intent.getStringExtra(EXTRA_FILE_PATH)
        fileName = intent.getStringExtra(EXTRA_FILE_NAME)
        
        setupToolbar()
        loadTextFile()
    }
    
    /**
     * Configurar la toolbar
     */
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        supportActionBar?.title = fileName ?: getString(R.string.text_viewer_title)
        
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }
    
    /**
     * Cargar y mostrar el contenido del archivo de texto
     */
    private fun loadTextFile() {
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
        binding.scrollView.visibility = android.view.View.GONE
        
        // Cargar archivo en un hilo de fondo
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val content = readFileContent(file)
                
                withContext(Dispatchers.Main) {
                    displayContent(content)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showError("Error al leer el archivo: ${e.message}")
                }
            }
        }
    }
    
    /**
     * Leer el contenido del archivo
     */
    private suspend fun readFileContent(file: File): String {
        return withContext(Dispatchers.IO) {
            try {
                // Verificar el tamaño del archivo para evitar cargar archivos muy grandes
                val maxSize = 10 * 1024 * 1024 // 10 MB
                if (file.length() > maxSize) {
                    throw Exception("El archivo es demasiado grande (máximo 10 MB)")
                }
                
                // Leer el archivo con InputStreamReader para manejar diferentes codificaciones
                FileInputStream(file).use { fis ->
                    InputStreamReader(fis, "UTF-8").use { reader ->
                        reader.readText()
                    }
                }
            } catch (e: Exception) {
                // Intentar con codificación por defecto del sistema
                try {
                    file.readText()
                } catch (e2: Exception) {
                    throw Exception("No se pudo leer el archivo con ninguna codificación")
                }
            }
        }
    }
    
    /**
     * Mostrar el contenido en el TextView
     */
    private fun displayContent(content: String) {
        binding.progressBar.visibility = android.view.View.GONE
        binding.scrollView.visibility = android.view.View.VISIBLE
        
        binding.textContent.text = content
        
        // Actualizar información del archivo
        updateFileInfo(content)
    }
    
    /**
     * Actualizar información del archivo
     */
    private fun updateFileInfo(content: String) {
        val file = File(filePath!!)
        val lines = content.lines().size
        val characters = content.length
        val words = content.split("\\s+".toRegex()).filter { it.isNotEmpty() }.size
        val size = formatFileSize(file.length())
        
        val info = "Líneas: $lines • Palabras: $words • Caracteres: $characters • Tamaño: $size"
        binding.fileInfo.text = info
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
        binding.scrollView.visibility = android.view.View.GONE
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
    
    companion object {
        const val EXTRA_FILE_PATH = "extra_file_path"
        const val EXTRA_FILE_NAME = "extra_file_name"
    }
}
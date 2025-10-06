package com.ipn.escom.gestorarchivos.ui.explorer

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ipn.escom.gestorarchivos.data.repository.FileRepository
import com.ipn.escom.gestorarchivos.models.FileItem
import com.ipn.escom.gestorarchivos.utils.FileUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.*

/**
 * ViewModel para el explorador de archivos
 * Maneja la navegación, listado de archivos y operaciones básicas
 */
class FileExplorerViewModel(private val repository: FileRepository) : ViewModel() {
    
    // Estado del directorio actual
    private val _currentDirectory = MutableLiveData<File>()
    val currentDirectory: LiveData<File> = _currentDirectory
    
    // Lista de archivos en el directorio actual
    private val _filesList = MutableLiveData<List<FileItem>>()
    val filesList: LiveData<List<FileItem>> = _filesList
    
    // Estado de carga
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    // Errores
    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error
    
    // Historial de navegación para el botón de retroceso
    private val navigationStack = Stack<File>()
    
    /**
     * Navegar a un directorio específico
     */
    fun navigateToDirectory(directory: File) {
        if (!directory.exists() || !directory.isDirectory) {
            _error.value = "El directorio no existe o no es accesible"
            return
        }
        
        // Agregar el directorio actual al stack si no es el mismo
        _currentDirectory.value?.let { current ->
            if (current != directory) {
                navigationStack.push(current)
            }
        }
        
        _currentDirectory.value = directory
        loadDirectoryContents(directory)
    }
    
    /**
     * Navegar hacia atrás en el historial
     */
    fun navigateUp(): Boolean {
        return if (navigationStack.isNotEmpty()) {
            val previousDirectory = navigationStack.pop()
            _currentDirectory.value = previousDirectory
            loadDirectoryContents(previousDirectory)
            true
        } else {
            // Intentar ir al directorio padre
            _currentDirectory.value?.parentFile?.let { parent ->
                _currentDirectory.value = parent
                loadDirectoryContents(parent)
                true
            } ?: false
        }
    }
    
    /**
     * Refrescar el directorio actual
     */
    fun refreshCurrentDirectory() {
        _currentDirectory.value?.let { directory ->
            loadDirectoryContents(directory)
        }
    }
    
    /**
     * Cargar el contenido de un directorio
     */
    private fun loadDirectoryContents(directory: File) {
        _isLoading.value = true
        _error.value = ""
        
        viewModelScope.launch {
            try {
                val files = withContext(Dispatchers.IO) {
                    FileUtils.listFilesSafely(directory)
                        .map { file -> FileItem(file) }
                        .sortedWith(compareBy<FileItem> { !it.isDirectory }.thenBy { it.name.lowercase() })
                }
                
                _filesList.value = files
                _isLoading.value = false
                
            } catch (e: Exception) {
                _error.value = "Error al cargar el directorio: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Agregar un archivo al historial de recientes
     */
    fun addToRecent(file: File) {
        viewModelScope.launch {
            repository.addToRecent(file)
        }
    }
    
    /**
     * Agregar/quitar un archivo de favoritos
     */
    fun toggleFavorite(file: File) {
        viewModelScope.launch {
            try {
                val isFavorite = repository.isFavorite(file.absolutePath)
                
                if (isFavorite) {
                    repository.removeFromFavorites(file.absolutePath)
                } else {
                    repository.addToFavorites(file)
                }
                
                // Refrescar la lista para actualizar el indicador de favorito
                refreshCurrentDirectory()
                
            } catch (e: Exception) {
                _error.value = "Error al actualizar favoritos: ${e.message}"
            }
        }
    }
    
    /**
     * Crear una nueva carpeta
     */
    fun createFolder(folderName: String) {
        _currentDirectory.value?.let { currentDir ->
            viewModelScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val newFolder = File(currentDir, folderName)
                        if (newFolder.exists()) {
                            throw Exception("Ya existe una carpeta con ese nombre")
                        }
                        
                        if (!newFolder.mkdirs()) {
                            throw Exception("No se pudo crear la carpeta")
                        }
                    }
                    
                    // Refrescar la lista
                    refreshCurrentDirectory()
                    
                } catch (e: Exception) {
                    _error.value = "Error al crear carpeta: ${e.message}"
                }
            }
        }
    }
    
    /**
     * Renombrar un archivo o carpeta
     */
    fun renameFile(file: File, newName: String) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val newFile = File(file.parentFile, newName)
                    if (newFile.exists()) {
                        throw Exception("Ya existe un archivo con ese nombre")
                    }
                    
                    if (!file.renameTo(newFile)) {
                        throw Exception("No se pudo renombrar el archivo")
                    }
                }
                
                // Refrescar la lista
                refreshCurrentDirectory()
                
            } catch (e: Exception) {
                _error.value = "Error al renombrar: ${e.message}"
            }
        }
    }
    
    /**
     * Eliminar un archivo o carpeta
     */
    fun deleteFile(file: File) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (!FileUtils.deleteRecursively(file)) {
                        throw Exception("No se pudo eliminar el archivo")
                    }
                }
                
                // Refrescar la lista
                refreshCurrentDirectory()
                
            } catch (e: Exception) {
                _error.value = "Error al eliminar: ${e.message}"
            }
        }
    }
    
    /**
     * Copiar un archivo
     */
    fun copyFile(source: File, destination: File) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (!FileUtils.copyFileSafely(source, destination)) {
                        throw Exception("No se pudo copiar el archivo")
                    }
                }
                
                // Refrescar la lista
                refreshCurrentDirectory()
                
            } catch (e: Exception) {
                _error.value = "Error al copiar: ${e.message}"
            }
        }
    }
    
    /**
     * Mover un archivo
     */
    fun moveFile(source: File, destination: File) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (!FileUtils.moveFileSafely(source, destination)) {
                        throw Exception("No se pudo mover el archivo")
                    }
                }
                
                // Refrescar la lista
                refreshCurrentDirectory()
                
            } catch (e: Exception) {
                _error.value = "Error al mover: ${e.message}"
            }
        }
    }
    
    /**
     * Abrir archivo con aplicación externa
     */
    fun openWithExternalApp(context: Context, fileItem: FileItem) {
        try {
            val file = File(fileItem.path)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )
            
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, fileItem.mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            val chooser = Intent.createChooser(intent, "Abrir con...")
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(chooser)
            } else {
                _error.value = "No se encontró una aplicación para abrir este archivo"
            }
            
        } catch (e: Exception) {
            _error.value = "Error al abrir el archivo: ${e.message}"
        }
    }
}

/**
 * Factory para crear instancias del FileExplorerViewModel
 */
class FileExplorerViewModelFactory(
    private val repository: FileRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FileExplorerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FileExplorerViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
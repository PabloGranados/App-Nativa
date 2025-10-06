package com.ipn.escom.gestorarchivos.data.repository

import androidx.lifecycle.LiveData
import com.ipn.escom.gestorarchivos.data.dao.FavoriteFileDao
import com.ipn.escom.gestorarchivos.data.dao.RecentFileDao
import com.ipn.escom.gestorarchivos.data.entities.FavoriteFile
import com.ipn.escom.gestorarchivos.data.entities.RecentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date
import java.io.File

/**
 * Repositorio para gestionar los datos de archivos
 * Actúa como una capa de abstracción entre la UI y las fuentes de datos
 */
class FileRepository(
    private val favoriteFileDao: FavoriteFileDao,
    private val recentFileDao: RecentFileDao
) {
    
    // === FAVORITOS ===
    
    /**
     * Obtener todos los archivos favoritos
     */
    fun getAllFavorites(): LiveData<List<FavoriteFile>> = favoriteFileDao.getAllFavorites()
    
    /**
     * Verificar si un archivo está en favoritos
     */
    suspend fun isFavorite(filePath: String): Boolean = withContext(Dispatchers.IO) {
        favoriteFileDao.isFavorite(filePath)
    }
    
    /**
     * Agregar un archivo a favoritos
     */
    suspend fun addToFavorites(file: File): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val favoriteFile = FavoriteFile(
                filePath = file.absolutePath,
                fileName = file.name,
                fileSize = if (file.isFile) file.length() else 0L,
                fileType = getFileType(file),
                isDirectory = file.isDirectory,
                dateAdded = Date(),
                lastModified = Date(file.lastModified())
            )
            val id = favoriteFileDao.insertFavorite(favoriteFile)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Remover un archivo de favoritos
     */
    suspend fun removeFromFavorites(filePath: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val deletedRows = favoriteFileDao.deleteFavoriteByPath(filePath)
            Result.success(deletedRows)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Buscar en favoritos
     */
    fun searchFavorites(query: String): LiveData<List<FavoriteFile>> = 
        favoriteFileDao.searchFavorites(query)
    
    /**
     * Limpiar todos los favoritos
     */
    suspend fun clearAllFavorites(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val deletedRows = favoriteFileDao.clearAllFavorites()
            Result.success(deletedRows)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // === ARCHIVOS RECIENTES ===
    
    /**
     * Obtener todos los archivos recientes
     */
    fun getAllRecent(): LiveData<List<RecentFile>> = recentFileDao.getAllRecent()
    
    /**
     * Agregar un archivo al historial de recientes
     */
    suspend fun addToRecent(file: File): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val existing = recentFileDao.getRecentByPath(file.absolutePath)
            
            if (existing != null) {
                // Si ya existe, actualizar el contador y fecha
                recentFileDao.updateAccessInfo(file.absolutePath, Date())
                Result.success(existing.id)
            } else {
                // Si no existe, crear nuevo registro
                val recentFile = RecentFile(
                    filePath = file.absolutePath,
                    fileName = file.name,
                    fileSize = if (file.isFile) file.length() else 0L,
                    fileType = getFileType(file),
                    isDirectory = file.isDirectory,
                    accessCount = 1,
                    lastAccessed = Date(),
                    lastModified = Date(file.lastModified())
                )
                val id = recentFileDao.insertRecent(recentFile)
                
                // Limpiar archivos antiguos para mantener solo los 50 más recientes
                recentFileDao.cleanupOldRecent()
                
                Result.success(id)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Buscar en archivos recientes
     */
    fun searchRecent(query: String): LiveData<List<RecentFile>> = 
        recentFileDao.searchRecent(query)
    
    /**
     * Obtener archivos más accedidos
     */
    fun getMostAccessed(): LiveData<List<RecentFile>> = recentFileDao.getMostAccessed()
    
    /**
     * Limpiar todo el historial de recientes
     */
    suspend fun clearAllRecent(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val deletedRows = recentFileDao.clearAllRecent()
            Result.success(deletedRows)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Remover un archivo específico del historial de recientes
     */
    suspend fun removeFromRecent(filePath: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val deletedRows = recentFileDao.deleteRecentByPath(filePath)
            Result.success(deletedRows)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // === UTILIDADES ===
    
    /**
     * Determinar el tipo de archivo basado en su extensión
     */
    private fun getFileType(file: File): String {
        if (file.isDirectory) return "folder"
        
        val extension = file.extension.lowercase()
        return when (extension) {
            // Texto
            "txt", "md", "log", "json", "xml", "csv", "yaml", "yml" -> "text"
            
            // Imágenes
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "svg" -> "image"
            
            // Videos
            "mp4", "avi", "mkv", "mov", "wmv", "flv", "webm", "m4v" -> "video"
            
            // Audio
            "mp3", "wav", "flac", "aac", "ogg", "wma", "m4a" -> "audio"
            
            // Documentos
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "odt", "ods", "odp" -> "document"
            
            // Archivos comprimidos
            "zip", "rar", "7z", "tar", "gz", "bz2", "xz" -> "archive"
            
            // Código
            "java", "kt", "py", "js", "html", "css", "cpp", "c", "h", "php", "rb", "go" -> "code"
            
            // APK
            "apk" -> "android"
            
            else -> "unknown"
        }
    }
}
package com.ipn.escom.gestorarchivos.utils

import android.content.Context
import android.os.Environment
import android.os.StatFs
import java.io.File
import java.text.DecimalFormat
import kotlin.math.log10
import kotlin.math.pow

/**
 * Utilidades para operaciones con archivos
 */
object FileUtils {
    
    /**
     * Formatear el tamaño de un archivo en formato legible
     */
    fun formatFileSize(size: Long): String {
        if (size <= 0) return "0 B"
        
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (log10(size.toDouble()) / log10(1024.0)).toInt()
        
        return DecimalFormat("#,##0.#").format(
            size / 1024.0.pow(digitGroups.toDouble())
        ) + " " + units[digitGroups]
    }
    
    /**
     * Obtener el directorio raíz del almacenamiento externo
     */
    fun getExternalStorageDirectory(): File? {
        return if (Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED) {
            Environment.getExternalStorageDirectory()
        } else {
            null
        }
    }
    
    /**
     * Obtener el directorio de almacenamiento interno de la aplicación
     */
    fun getInternalStorageDirectory(context: Context): File {
        return context.filesDir
    }
    
    /**
     * Obtener todos los directorios de almacenamiento disponibles
     */
    fun getStorageDirectories(context: Context): List<File> {
        val directories = mutableListOf<File>()
        
        // Almacenamiento interno
        directories.add(getInternalStorageDirectory(context))
        
        // Almacenamiento externo principal
        getExternalStorageDirectory()?.let { directories.add(it) }
        
        // Almacenamientos externos adicionales (SD cards, USB)
        context.getExternalFilesDirs(null)?.forEach { externalDir ->
            externalDir?.let { 
                // Navegar hacia arriba para obtener la raíz del almacenamiento
                var root = it
                while (root.parent != null && root.parent != "/storage" && root.parent != "/") {
                    root = root.parentFile ?: break
                }
                if (root.exists() && root.canRead() && !directories.contains(root)) {
                    directories.add(root)
                }
            }
        }
        
        return directories.filter { it.exists() && it.canRead() }
    }
    
    /**
     * Verificar si un archivo/directorio existe y es accesible
     */
    fun isAccessible(file: File): Boolean {
        return try {
            file.exists() && file.canRead()
        } catch (e: SecurityException) {
            false
        }
    }
    
    /**
     * Obtener el espacio libre en el dispositivo de almacenamiento
     */
    fun getAvailableSpace(file: File): Long {
        return try {
            val stat = StatFs(file.absolutePath)
            stat.availableBlocksLong * stat.blockSizeLong
        } catch (e: Exception) {
            -1L
        }
    }
    
    /**
     * Obtener el espacio total en el dispositivo de almacenamiento
     */
    fun getTotalSpace(file: File): Long {
        return try {
            val stat = StatFs(file.absolutePath)
            stat.blockCountLong * stat.blockSizeLong
        } catch (e: Exception) {
            -1L
        }
    }
    
    /**
     * Verificar si un nombre de archivo es válido
     */
    fun isValidFileName(name: String): Boolean {
        if (name.isBlank()) return false
        
        // Caracteres no permitidos en nombres de archivo
        val invalidChars = charArrayOf('\\', '/', ':', '*', '?', '"', '<', '>', '|')
        return !name.any { it in invalidChars }
    }
    
    /**
     * Limpiar un nombre de archivo removiendo caracteres no válidos
     */
    fun sanitizeFileName(name: String): String {
        val invalidChars = charArrayOf('\\', '/', ':', '*', '?', '"', '<', '>', '|')
        return name.filter { it !in invalidChars }.trim()
    }
    
    /**
     * Obtener una lista de archivos seguros (maneja excepciones)
     */
    fun listFilesSafely(directory: File): Array<File> {
        return try {
            directory.listFiles() ?: emptyArray()
        } catch (e: SecurityException) {
            emptyArray()
        } catch (e: Exception) {
            emptyArray()
        }
    }
    
    /**
     * Verificar si un archivo es una imagen
     */
    fun isImageFile(file: File): Boolean {
        val imageExtensions = setOf("jpg", "jpeg", "png", "gif", "bmp", "webp", "svg")
        return file.extension.lowercase() in imageExtensions
    }
    
    /**
     * Verificar si un archivo es de texto
     */
    fun isTextFile(file: File): Boolean {
        val textExtensions = setOf("txt", "md", "log", "json", "xml", "csv", "yaml", "yml")
        return file.extension.lowercase() in textExtensions
    }
    
    /**
     * Obtener un nombre único para un archivo (agregando número si ya existe)
     */
    fun getUniqueFileName(parentDir: File, baseName: String): String {
        var fileName = baseName
        var counter = 1
        val nameWithoutExt = baseName.substringBeforeLast('.')
        val extension = if (baseName.contains('.')) ".${baseName.substringAfterLast('.')}" else ""
        
        while (File(parentDir, fileName).exists()) {
            fileName = "${nameWithoutExt}_${counter}${extension}"
            counter++
        }
        
        return fileName
    }
    
    /**
     * Copiar un archivo de forma segura
     */
    fun copyFileSafely(source: File, destination: File): Boolean {
        return try {
            if (!source.exists() || !source.canRead()) return false
            
            // Crear directorios padre si no existen
            destination.parentFile?.mkdirs()
            
            source.copyTo(destination, overwrite = true)
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Mover un archivo de forma segura
     */
    fun moveFileSafely(source: File, destination: File): Boolean {
        return try {
            if (!source.exists() || !source.canRead()) return false
            
            // Crear directorios padre si no existen
            destination.parentFile?.mkdirs()
            
            // Intentar renombrar primero (más eficiente)
            if (source.renameTo(destination)) {
                return true
            }
            
            // Si el renombrado falla, copiar y eliminar
            if (copyFileSafely(source, destination)) {
                source.delete()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Eliminar un archivo o directorio de forma recursiva y segura
     */
    fun deleteRecursively(file: File): Boolean {
        return try {
            if (file.isDirectory) {
                file.listFiles()?.forEach { child ->
                    deleteRecursively(child)
                }
            }
            file.delete()
        } catch (e: Exception) {
            false
        }
    }
}
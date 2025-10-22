package com.escom.gestordearchivos.data.repository

import android.content.Context
import android.os.Build
import android.os.Environment
import android.util.Log
import com.escom.gestordearchivos.data.database.*
import com.escom.gestordearchivos.domain.FileItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * Repositorio que gestiona todas las operaciones con archivos
 * Implementa la lógica de negocio para navegación, gestión y persistencia
 */
class FileRepository(private val context: Context) {
    private val database = FileManagerDatabase.getDatabase(context)
    private val recentFileDao = database.recentFileDao()
    private val favoriteFileDao = database.favoriteFileDao()
    private val thumbnailCacheDao = database.thumbnailCacheDao()

    /**
     * Obtiene el directorio raíz del almacenamiento accesible
     */
    fun getRootDirectory(): File {
        // Intentar diferentes rutas en orden de preferencia
        val possibleRoots = listOf(
            Environment.getExternalStorageDirectory(), // /storage/emulated/0
            File("/storage/emulated/0"), // Explícito
            File("/sdcard"), // Alias común
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM),
            context.getExternalFilesDir(null),
            context.filesDir
        )

        Log.d("FileRepository", "Buscando directorio raíz accesible...")
        possibleRoots.forEachIndexed { index, dir ->
            val exists = dir?.exists() ?: false
            val canRead = dir?.canRead() ?: false
            val listFiles = try { dir?.listFiles()?.size ?: 0 } catch (e: Exception) { -1 }
            Log.d("FileRepository", "[$index] ${dir?.absolutePath}: exists=$exists, canRead=$canRead, files=$listFiles")
        }

        // Retornar el primer directorio que existe y es legible
        val selectedRoot = possibleRoots.firstOrNull { dir ->
            dir != null && dir.exists() && dir.canRead() && dir.listFiles() != null
        } ?: Environment.getExternalStorageDirectory() // Fallback
        
        Log.d("FileRepository", "Directorio raíz seleccionado: ${selectedRoot.absolutePath}")
        return selectedRoot
    }

    /**
     * Lista todos los archivos y carpetas en un directorio
     * @param directory Directorio a listar
     * @return Lista de FileItem ordenada (carpetas primero, luego archivos)
     */
    suspend fun listFiles(directory: File): Result<List<FileItem>> = withContext(Dispatchers.IO) {
        try {
            Log.d("FileRepository", "listFiles() llamado para: ${directory.absolutePath}")
            
            if (!directory.exists()) {
                Log.e("FileRepository", "El directorio no existe: ${directory.absolutePath}")
                return@withContext Result.failure(Exception("El directorio no existe"))
            }
            
            if (!directory.isDirectory) {
                Log.e("FileRepository", "No es un directorio: ${directory.absolutePath}")
                return@withContext Result.failure(Exception("No es un directorio válido"))
            }
            
            if (!directory.canRead()) {
                Log.e("FileRepository", "No se puede leer el directorio: ${directory.absolutePath}")
                return@withContext Result.failure(Exception("No tienes permisos para leer este directorio"))
            }

            val rawFiles = directory.listFiles()
            Log.d("FileRepository", "listFiles() retornó: ${rawFiles?.size ?: 0} archivos")
            
            if (rawFiles == null) {
                Log.e("FileRepository", "listFiles() retornó null - probablemente sin permisos")
                return@withContext Result.failure(Exception("No se puede acceder al directorio. Verifica los permisos."))
            }

            val files = rawFiles.map { file ->
                FileItem(file)
            }.sortedWith(
                compareBy<FileItem> { !it.isDirectory }
                    .thenBy { it.name.lowercase() }
            )
            
            Log.d("FileRepository", "Archivos procesados y ordenados: ${files.size}")
            Result.success(files)
        } catch (e: SecurityException) {
            Log.e("FileRepository", "SecurityException al listar archivos", e)
            Result.failure(Exception("No tienes permisos para acceder a este directorio"))
        } catch (e: Exception) {
            Log.e("FileRepository", "Exception al listar archivos", e)
            Result.failure(e)
        }
    }

    /**
     * Busca archivos por nombre en un directorio y sus subdirectorios
     */
    suspend fun searchFiles(directory: File, query: String): Result<List<FileItem>> = 
        withContext(Dispatchers.IO) {
            try {
                val results = mutableListOf<FileItem>()
                searchRecursive(directory, query.lowercase(), results)
                Result.success(results.sortedBy { it.name.lowercase() })
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun searchRecursive(directory: File, query: String, results: MutableList<FileItem>) {
        try {
            directory.listFiles()?.forEach { file ->
                if (file.name.lowercase().contains(query)) {
                    results.add(FileItem(file))
                }
                if (file.isDirectory && results.size < 100) { // Limitar resultados
                    searchRecursive(file, query, results)
                }
            }
        } catch (e: SecurityException) {
            // Ignorar directorios sin permisos
        }
    }

    /**
     * Crea una nueva carpeta
     */
    suspend fun createFolder(parentDir: File, folderName: String): Result<File> = 
        withContext(Dispatchers.IO) {
            try {
                val newFolder = File(parentDir, folderName)
                if (newFolder.exists()) {
                    return@withContext Result.failure(Exception("Ya existe una carpeta con ese nombre"))
                }
                if (newFolder.mkdir()) {
                    Result.success(newFolder)
                } else {
                    Result.failure(Exception("No se pudo crear la carpeta"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * Renombra un archivo o carpeta
     */
    suspend fun renameFile(file: File, newName: String): Result<File> = 
        withContext(Dispatchers.IO) {
            try {
                val newFile = File(file.parent, newName)
                if (newFile.exists()) {
                    return@withContext Result.failure(Exception("Ya existe un archivo con ese nombre"))
                }
                if (file.renameTo(newFile)) {
                    Result.success(newFile)
                } else {
                    Result.failure(Exception("No se pudo renombrar el archivo"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * Copia un archivo o carpeta
     */
    suspend fun copyFile(source: File, destinationDir: File): Result<File> = 
        withContext(Dispatchers.IO) {
            try {
                val destination = File(destinationDir, source.name)
                if (destination.exists()) {
                    return@withContext Result.failure(Exception("Ya existe un archivo con ese nombre"))
                }

                if (source.isDirectory) {
                    copyDirectory(source, destination)
                } else {
                    source.copyTo(destination, overwrite = false)
                }
                Result.success(destination)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun copyDirectory(source: File, destination: File) {
        if (!destination.exists()) {
            destination.mkdirs()
        }
        source.listFiles()?.forEach { file ->
            val newFile = File(destination, file.name)
            if (file.isDirectory) {
                copyDirectory(file, newFile)
            } else {
                file.copyTo(newFile, overwrite = false)
            }
        }
    }

    /**
     * Mueve un archivo o carpeta
     */
    suspend fun moveFile(source: File, destinationDir: File): Result<File> = 
        withContext(Dispatchers.IO) {
            try {
                val destination = File(destinationDir, source.name)
                if (destination.exists()) {
                    return@withContext Result.failure(Exception("Ya existe un archivo con ese nombre"))
                }
                if (source.renameTo(destination)) {
                    Result.success(destination)
                } else {
                    Result.failure(Exception("No se pudo mover el archivo"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * Elimina un archivo o carpeta
     */
    suspend fun deleteFile(file: File): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (file.isDirectory) {
                file.deleteRecursively()
            } else {
                file.delete()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Métodos para archivos recientes
    fun getRecentFiles(): Flow<List<RecentFileEntity>> = recentFileDao.getAllRecentFiles()

    suspend fun addRecentFile(fileItem: FileItem) {
        recentFileDao.insertRecentFile(
            RecentFileEntity(
                path = fileItem.path,
                name = fileItem.name,
                lastAccessed = System.currentTimeMillis(),
                fileType = fileItem.extension,
                size = fileItem.size
            )
        )
    }

    suspend fun clearRecentFiles() = recentFileDao.clearAllRecentFiles()

    // Métodos para favoritos
    fun getFavorites(): Flow<List<FavoriteFileEntity>> = favoriteFileDao.getAllFavorites()

    suspend fun addFavorite(fileItem: FileItem) {
        favoriteFileDao.insertFavorite(
            FavoriteFileEntity(
                path = fileItem.path,
                name = fileItem.name,
                addedDate = System.currentTimeMillis(),
                fileType = fileItem.extension
            )
        )
    }

    suspend fun removeFavorite(path: String) = favoriteFileDao.deleteFavorite(path)

    suspend fun isFavorite(path: String): Boolean = favoriteFileDao.isFavorite(path)
}

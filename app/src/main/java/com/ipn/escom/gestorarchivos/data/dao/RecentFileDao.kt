package com.ipn.escom.gestorarchivos.data.dao

import androidx.room.*
import androidx.lifecycle.LiveData
import com.ipn.escom.gestorarchivos.data.entities.RecentFile
import java.util.Date

/**
 * DAO para gestionar archivos recientes
 */
@Dao
interface RecentFileDao {
    
    /**
     * Obtener todos los archivos recientes ordenados por último acceso
     */
    @Query("SELECT * FROM recent_files ORDER BY last_accessed DESC LIMIT 50")
    fun getAllRecent(): LiveData<List<RecentFile>>
    
    /**
     * Obtener todos los archivos recientes de forma síncrona
     */
    @Query("SELECT * FROM recent_files ORDER BY last_accessed DESC LIMIT 50")
    suspend fun getAllRecentSync(): List<RecentFile>
    
    /**
     * Obtener un archivo reciente por su ruta
     */
    @Query("SELECT * FROM recent_files WHERE file_path = :filePath LIMIT 1")
    suspend fun getRecentByPath(filePath: String): RecentFile?
    
    /**
     * Buscar archivos recientes por nombre
     */
    @Query("SELECT * FROM recent_files WHERE file_name LIKE '%' || :query || '%' ORDER BY last_accessed DESC")
    fun searchRecent(query: String): LiveData<List<RecentFile>>
    
    /**
     * Insertar o actualizar un archivo reciente
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecent(recentFile: RecentFile): Long
    
    /**
     * Actualizar el contador de acceso y la fecha de último acceso
     */
    @Query("""
        UPDATE recent_files 
        SET access_count = access_count + 1, last_accessed = :accessDate 
        WHERE file_path = :filePath
    """)
    suspend fun updateAccessInfo(filePath: String, accessDate: Date): Int
    
    /**
     * Eliminar un archivo reciente por su ruta
     */
    @Query("DELETE FROM recent_files WHERE file_path = :filePath")
    suspend fun deleteRecentByPath(filePath: String): Int
    
    /**
     * Eliminar un archivo reciente
     */
    @Delete
    suspend fun deleteRecent(recentFile: RecentFile): Int
    
    /**
     * Limpiar archivos recientes más antiguos, manteniendo solo los últimos 50
     */
    @Query("""
        DELETE FROM recent_files 
        WHERE id NOT IN (
            SELECT id FROM recent_files 
            ORDER BY last_accessed DESC 
            LIMIT 50
        )
    """)
    suspend fun cleanupOldRecent(): Int
    
    /**
     * Limpiar todo el historial de archivos recientes
     */
    @Query("DELETE FROM recent_files")
    suspend fun clearAllRecent(): Int
    
    /**
     * Contar el número de archivos recientes
     */
    @Query("SELECT COUNT(*) FROM recent_files")
    suspend fun getRecentCount(): Int
    
    /**
     * Obtener los archivos más accedidos
     */
    @Query("SELECT * FROM recent_files ORDER BY access_count DESC, last_accessed DESC LIMIT 10")
    fun getMostAccessed(): LiveData<List<RecentFile>>
}
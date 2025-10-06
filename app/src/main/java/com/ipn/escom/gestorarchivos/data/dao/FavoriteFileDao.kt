package com.ipn.escom.gestorarchivos.data.dao

import androidx.room.*
import androidx.lifecycle.LiveData
import com.ipn.escom.gestorarchivos.data.entities.FavoriteFile

/**
 * DAO para gestionar archivos favoritos
 */
@Dao
interface FavoriteFileDao {
    
    /**
     * Obtener todos los archivos favoritos ordenados por fecha de agregado
     */
    @Query("SELECT * FROM favorites ORDER BY date_added DESC")
    fun getAllFavorites(): LiveData<List<FavoriteFile>>
    
    /**
     * Obtener todos los archivos favoritos de forma síncrona
     */
    @Query("SELECT * FROM favorites ORDER BY date_added DESC")
    suspend fun getAllFavoritesSync(): List<FavoriteFile>
    
    /**
     * Verificar si un archivo está en favoritos
     */
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE file_path = :filePath)")
    suspend fun isFavorite(filePath: String): Boolean
    
    /**
     * Obtener un archivo favorito por su ruta
     */
    @Query("SELECT * FROM favorites WHERE file_path = :filePath LIMIT 1")
    suspend fun getFavoriteByPath(filePath: String): FavoriteFile?
    
    /**
     * Buscar archivos favoritos por nombre
     */
    @Query("SELECT * FROM favorites WHERE file_name LIKE '%' || :query || '%' ORDER BY date_added DESC")
    fun searchFavorites(query: String): LiveData<List<FavoriteFile>>
    
    /**
     * Insertar un archivo a favoritos
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favoriteFile: FavoriteFile): Long
    
    /**
     * Eliminar un archivo de favoritos por su ruta
     */
    @Query("DELETE FROM favorites WHERE file_path = :filePath")
    suspend fun deleteFavoriteByPath(filePath: String): Int
    
    /**
     * Eliminar un archivo de favoritos
     */
    @Delete
    suspend fun deleteFavorite(favoriteFile: FavoriteFile): Int
    
    /**
     * Limpiar todos los favoritos
     */
    @Query("DELETE FROM favorites")
    suspend fun clearAllFavorites(): Int
    
    /**
     * Contar el número de favoritos
     */
    @Query("SELECT COUNT(*) FROM favorites")
    suspend fun getFavoritesCount(): Int
}
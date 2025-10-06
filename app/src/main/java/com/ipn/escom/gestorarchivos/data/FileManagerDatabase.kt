package com.ipn.escom.gestorarchivos.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.ipn.escom.gestorarchivos.data.entities.FavoriteFile
import com.ipn.escom.gestorarchivos.data.entities.RecentFile
import com.ipn.escom.gestorarchivos.data.dao.FavoriteFileDao
import com.ipn.escom.gestorarchivos.data.dao.RecentFileDao

/**
 * Base de datos Room para el Gestor de Archivos
 * Versión 1 - Base de datos inicial con favoritos y archivos recientes
 */
@Database(
    entities = [FavoriteFile::class, RecentFile::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FileManagerDatabase : RoomDatabase() {
    
    /**
     * DAO para gestionar archivos favoritos
     */
    abstract fun favoriteFileDao(): FavoriteFileDao
    
    /**
     * DAO para gestionar archivos recientes
     */
    abstract fun recentFileDao(): RecentFileDao
    
    companion object {
        // Singleton para evitar múltiples instancias de la base de datos
        @Volatile
        private var INSTANCE: FileManagerDatabase? = null
        
        /**
         * Obtener la instancia de la base de datos
         */
        fun getDatabase(context: Context): FileManagerDatabase {
            // Si la instancia no es nula, la devolvemos
            // Si es nula, synchronized nos asegura que solo un hilo puede ejecutar este bloque
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FileManagerDatabase::class.java,
                    "file_manager_database"
                )
                    .fallbackToDestructiveMigration() // En caso de cambios de esquema, recrea la BD
                    .build()
                INSTANCE = instance
                instance
            }
        }
        
        /**
         * Cerrar la base de datos
         */
        fun closeDatabase() {
            INSTANCE?.close()
            INSTANCE = null
        }
    }
}
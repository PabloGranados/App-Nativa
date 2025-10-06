package com.ipn.escom.gestorarchivos.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import java.util.Date

/**
 * Entidad para almacenar el historial de archivos recientes
 */
@Entity(tableName = "recent_files")
data class RecentFile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "file_path")
    val filePath: String,
    
    @ColumnInfo(name = "file_name")
    val fileName: String,
    
    @ColumnInfo(name = "file_size")
    val fileSize: Long,
    
    @ColumnInfo(name = "file_type")
    val fileType: String,
    
    @ColumnInfo(name = "is_directory")
    val isDirectory: Boolean,
    
    @ColumnInfo(name = "access_count")
    val accessCount: Int = 1,
    
    @ColumnInfo(name = "last_accessed")
    val lastAccessed: Date,
    
    @ColumnInfo(name = "last_modified")
    val lastModified: Date
)
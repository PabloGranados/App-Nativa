package com.ipn.escom.gestorarchivos.data

import androidx.room.TypeConverter
import java.util.Date

/**
 * Convertidores de tipo para Room Database
 */
class Converters {
    
    /**
     * Convertir timestamp a Date
     */
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }
    
    /**
     * Convertir Date a timestamp
     */
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}
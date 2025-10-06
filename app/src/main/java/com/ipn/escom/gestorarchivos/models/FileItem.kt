package com.ipn.escom.gestorarchivos.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.io.File
import java.util.Date

/**
 * Modelo de datos para representar un archivo o directorio
 */
@Parcelize
data class FileItem(
    val name: String,
    val path: String,
    val size: Long,
    val lastModified: Date,
    val isDirectory: Boolean,
    val isHidden: Boolean,
    val extension: String,
    val mimeType: String,
    val fileType: FileType,
    val permissions: FilePermissions
) : Parcelable {
    
    /**
     * Constructor desde File
     */
    constructor(file: File) : this(
        name = file.name,
        path = file.absolutePath,
        size = if (file.isFile) file.length() else 0L,
        lastModified = Date(file.lastModified()),
        isDirectory = file.isDirectory,
        isHidden = file.isHidden,
        extension = if (file.isFile) file.extension.lowercase() else "",
        mimeType = getMimeType(file),
        fileType = getFileType(file),
        permissions = FilePermissions(
            canRead = file.canRead(),
            canWrite = file.canWrite(),
            canExecute = file.canExecute()
        )
    )
    
    companion object {
        /**
         * Determinar el tipo MIME del archivo
         */
        private fun getMimeType(file: File): String {
            if (file.isDirectory) return "inode/directory"
            
            return when (file.extension.lowercase()) {
                // Texto
                "txt" -> "text/plain"
                "md" -> "text/markdown"
                "json" -> "application/json"
                "xml" -> "application/xml"
                "csv" -> "text/csv"
                "log" -> "text/plain"
                
                // Imágenes
                "jpg", "jpeg" -> "image/jpeg"
                "png" -> "image/png"
                "gif" -> "image/gif"
                "bmp" -> "image/bmp"
                "webp" -> "image/webp"
                "svg" -> "image/svg+xml"
                
                // Videos
                "mp4" -> "video/mp4"
                "avi" -> "video/x-msvideo"
                "mkv" -> "video/x-matroska"
                "mov" -> "video/quicktime"
                "wmv" -> "video/x-ms-wmv"
                "webm" -> "video/webm"
                
                // Audio
                "mp3" -> "audio/mpeg"
                "wav" -> "audio/wav"
                "flac" -> "audio/flac"
                "aac" -> "audio/aac"
                "ogg" -> "audio/ogg"
                
                // Documentos
                "pdf" -> "application/pdf"
                "doc" -> "application/msword"
                "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                "xls" -> "application/vnd.ms-excel"
                "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                "ppt" -> "application/vnd.ms-powerpoint"
                "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
                
                // Archivos comprimidos
                "zip" -> "application/zip"
                "rar" -> "application/x-rar-compressed"
                "7z" -> "application/x-7z-compressed"
                "tar" -> "application/x-tar"
                "gz" -> "application/gzip"
                
                // APK
                "apk" -> "application/vnd.android.package-archive"
                
                else -> "application/octet-stream"
            }
        }
        
        /**
         * Determinar el tipo de archivo
         */
        private fun getFileType(file: File): FileType {
            if (file.isDirectory) return FileType.FOLDER
            
            return when (file.extension.lowercase()) {
                "txt", "md", "log", "json", "xml", "csv", "yaml", "yml" -> FileType.TEXT
                "jpg", "jpeg", "png", "gif", "bmp", "webp", "svg" -> FileType.IMAGE
                "mp4", "avi", "mkv", "mov", "wmv", "flv", "webm", "m4v" -> FileType.VIDEO
                "mp3", "wav", "flac", "aac", "ogg", "wma", "m4a" -> FileType.AUDIO
                "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "odt", "ods", "odp" -> FileType.DOCUMENT
                "zip", "rar", "7z", "tar", "gz", "bz2", "xz" -> FileType.ARCHIVE
                "java", "kt", "py", "js", "html", "css", "cpp", "c", "h", "php", "rb", "go" -> FileType.CODE
                "apk" -> FileType.ANDROID
                else -> FileType.UNKNOWN
            }
        }
    }
}

/**
 * Tipos de archivos
 */
enum class FileType {
    FOLDER,
    TEXT,
    IMAGE,
    VIDEO,
    AUDIO,
    DOCUMENT,
    ARCHIVE,
    CODE,
    ANDROID,
    UNKNOWN
}

/**
 * Permisos de archivo
 */
@Parcelize
data class FilePermissions(
    val canRead: Boolean,
    val canWrite: Boolean,
    val canExecute: Boolean
) : Parcelable
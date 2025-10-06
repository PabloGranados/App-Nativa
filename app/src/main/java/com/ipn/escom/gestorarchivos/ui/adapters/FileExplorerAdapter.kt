package com.ipn.escom.gestorarchivos.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ipn.escom.gestorarchivos.R
import com.ipn.escom.gestorarchivos.databinding.ItemFileBinding
import com.ipn.escom.gestorarchivos.models.FileItem
import com.ipn.escom.gestorarchivos.models.FileType
import com.ipn.escom.gestorarchivos.utils.FileUtils
import java.text.SimpleDateFormat
import java.util.*

/**
 * Adaptador para mostrar archivos en el explorador
 */
class FileExplorerAdapter(
    private val onItemClick: (FileItem) -> Unit,
    private val onItemLongClick: (FileItem) -> Boolean,
    private val onMenuClick: (FileItem) -> Unit
) : ListAdapter<FileItem, FileExplorerAdapter.FileViewHolder>(FileItemDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val binding = ItemFileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FileViewHolder(binding, onItemClick, onItemLongClick, onMenuClick)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class FileViewHolder(
        private val binding: ItemFileBinding,
        private val onItemClick: (FileItem) -> Unit,
        private val onItemLongClick: (FileItem) -> Boolean,
        private val onMenuClick: (FileItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        fun bind(fileItem: FileItem) {
            binding.apply {
                fileName.text = fileItem.name
                
                // Formatear información secundaria
                val info = buildString {
                    if (!fileItem.isDirectory) {
                        append(FileUtils.formatFileSize(fileItem.size))
                        append(" • ")
                    }
                    append(dateFormat.format(fileItem.lastModified))
                }
                fileInfo.text = info
                
                // Configurar icono según el tipo
                fileIcon.setImageResource(getFileIcon(fileItem))
                
                // Ocultar indicador de favorito por defecto
                favoriteIndicator.visibility = android.view.View.GONE
                
                // Configurar listeners
                cardView.setOnClickListener { onItemClick(fileItem) }
                cardView.setOnLongClickListener { onItemLongClick(fileItem) }
                menuButton.setOnClickListener { onMenuClick(fileItem) }
            }
        }

        private fun getFileIcon(fileItem: FileItem): Int {
            return when {
                fileItem.isDirectory -> R.drawable.ic_folder
                fileItem.fileType == FileType.TEXT -> R.drawable.ic_file
                fileItem.fileType == FileType.IMAGE -> R.drawable.ic_file
                fileItem.fileType == FileType.VIDEO -> R.drawable.ic_file
                fileItem.fileType == FileType.AUDIO -> R.drawable.ic_file
                fileItem.fileType == FileType.DOCUMENT -> R.drawable.ic_file
                fileItem.fileType == FileType.ARCHIVE -> R.drawable.ic_file
                fileItem.fileType == FileType.CODE -> R.drawable.ic_file
                fileItem.fileType == FileType.ANDROID -> R.drawable.ic_file
                else -> R.drawable.ic_file
            }
        }
    }
}

class FileItemDiffCallback : DiffUtil.ItemCallback<FileItem>() {
    override fun areItemsTheSame(oldItem: FileItem, newItem: FileItem): Boolean {
        return oldItem.path == newItem.path
    }

    override fun areContentsTheSame(oldItem: FileItem, newItem: FileItem): Boolean {
        return oldItem == newItem
    }
}
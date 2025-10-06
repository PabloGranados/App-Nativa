package com.ipn.escom.gestorarchivos.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ipn.escom.gestorarchivos.data.entities.RecentFile
import com.ipn.escom.gestorarchivos.databinding.ItemFileBinding
import com.ipn.escom.gestorarchivos.utils.FileUtils
import java.text.SimpleDateFormat
import java.util.*

/**
 * Adaptador para mostrar archivos recientes en RecyclerView
 */
class RecentFilesAdapter(
    private val onItemClick: (RecentFile) -> Unit
) : ListAdapter<RecentFile, RecentFilesAdapter.RecentFileViewHolder>(RecentFileDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecentFileViewHolder {
        val binding = ItemFileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RecentFileViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: RecentFileViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class RecentFileViewHolder(
        private val binding: ItemFileBinding,
        private val onItemClick: (RecentFile) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        fun bind(recentFile: RecentFile) {
            binding.apply {
                fileName.text = recentFile.fileName
                
                // Formatear información secundaria
                val sizeText = FileUtils.formatFileSize(recentFile.fileSize)
                val dateText = dateFormat.format(recentFile.lastAccessed)
                val accessText = if (recentFile.accessCount > 1) " • ${recentFile.accessCount} veces" else ""
                fileInfo.text = "$sizeText • $dateText$accessText"
                
                // Configurar icono según el tipo
                fileIcon.setImageResource(getFileIcon(recentFile.fileType, recentFile.isDirectory))
                
                // Ocultar indicador de favorito para archivos recientes
                favoriteIndicator.visibility = android.view.View.GONE
                
                // Configurar click listener
                cardView.setOnClickListener {
                    onItemClick(recentFile)
                }
                
                // Configurar menú (por ahora oculto)
                menuButton.visibility = android.view.View.GONE
            }
        }

        private fun getFileIcon(fileType: String, isDirectory: Boolean): Int {
            return when {
                isDirectory -> com.ipn.escom.gestorarchivos.R.drawable.ic_folder
                fileType == "text" -> com.ipn.escom.gestorarchivos.R.drawable.ic_file
                fileType == "image" -> com.ipn.escom.gestorarchivos.R.drawable.ic_file
                else -> com.ipn.escom.gestorarchivos.R.drawable.ic_file
            }
        }
    }
}

class RecentFileDiffCallback : DiffUtil.ItemCallback<RecentFile>() {
    override fun areItemsTheSame(oldItem: RecentFile, newItem: RecentFile): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: RecentFile, newItem: RecentFile): Boolean {
        return oldItem == newItem
    }
}
package com.ipn.escom.gestorarchivos.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ipn.escom.gestorarchivos.data.entities.FavoriteFile
import com.ipn.escom.gestorarchivos.databinding.ItemFileBinding
import com.ipn.escom.gestorarchivos.utils.FileUtils
import java.text.SimpleDateFormat
import java.util.*

/**
 * Adaptador para mostrar archivos favoritos en RecyclerView
 */
class FavoriteFilesAdapter(
    private val onItemClick: (FavoriteFile) -> Unit
) : ListAdapter<FavoriteFile, FavoriteFilesAdapter.FavoriteFileViewHolder>(FavoriteFileDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteFileViewHolder {
        val binding = ItemFileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FavoriteFileViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: FavoriteFileViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class FavoriteFileViewHolder(
        private val binding: ItemFileBinding,
        private val onItemClick: (FavoriteFile) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        fun bind(favoriteFile: FavoriteFile) {
            binding.apply {
                fileName.text = favoriteFile.fileName
                
                // Formatear información secundaria
                val sizeText = FileUtils.formatFileSize(favoriteFile.fileSize)
                val dateText = dateFormat.format(favoriteFile.lastModified)
                fileInfo.text = "$sizeText • $dateText"
                
                // Configurar icono según el tipo
                fileIcon.setImageResource(getFileIcon(favoriteFile.fileType, favoriteFile.isDirectory))
                
                // Mostrar indicador de favorito
                favoriteIndicator.visibility = android.view.View.VISIBLE
                
                // Configurar click listener
                cardView.setOnClickListener {
                    onItemClick(favoriteFile)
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

class FavoriteFileDiffCallback : DiffUtil.ItemCallback<FavoriteFile>() {
    override fun areItemsTheSame(oldItem: FavoriteFile, newItem: FavoriteFile): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: FavoriteFile, newItem: FavoriteFile): Boolean {
        return oldItem == newItem
    }
}
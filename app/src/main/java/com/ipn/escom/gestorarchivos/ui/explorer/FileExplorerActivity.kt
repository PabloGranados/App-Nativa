package com.ipn.escom.gestorarchivos.ui.explorer

import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.ipn.escom.gestorarchivos.GestorArchivosApplication
import com.ipn.escom.gestorarchivos.R
import com.ipn.escom.gestorarchivos.databinding.ActivityFileExplorerBinding
import com.ipn.escom.gestorarchivos.models.FileItem
import com.ipn.escom.gestorarchivos.ui.adapters.FileExplorerAdapter
import com.ipn.escom.gestorarchivos.ui.viewer.ImageViewerActivity
import com.ipn.escom.gestorarchivos.ui.viewer.TextViewerActivity
import com.ipn.escom.gestorarchivos.utils.PermissionUtils
import java.io.File

/**
 * Actividad principal del explorador de archivos
 * Permite navegar por el sistema de archivos y gestionar archivos/carpetas
 */
class FileExplorerActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityFileExplorerBinding
    private lateinit var adapter: FileExplorerAdapter
    
    // ViewModel para manejar la lógica del explorador
    private val viewModel: FileExplorerViewModel by viewModels {
        FileExplorerViewModelFactory((application as GestorArchivosApplication).repository)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityFileExplorerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupRecyclerView()
        setupSwipeRefresh()
        setupFab()
        observeViewModel()
        
        // Verificar permisos y cargar directorio inicial
        if (PermissionUtils.hasStoragePermission(this)) {
            loadInitialDirectory()
        } else {
            PermissionUtils.requestStoragePermission(this)
        }
    }
    
    /**
     * Configurar la toolbar
     */
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }
    
    /**
     * Configurar el RecyclerView
     */
    private fun setupRecyclerView() {
        adapter = FileExplorerAdapter(
            onItemClick = { fileItem -> onFileItemClick(fileItem) },
            onItemLongClick = { fileItem -> onFileItemLongClick(fileItem) },
            onMenuClick = { fileItem -> showFileMenu(fileItem) }
        )
        
        binding.recyclerViewFiles.apply {
            layoutManager = LinearLayoutManager(this@FileExplorerActivity)
            adapter = this@FileExplorerActivity.adapter
        }
    }
    
    /**
     * Configurar el SwipeRefreshLayout
     */
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshCurrentDirectory()
        }
    }
    
    /**
     * Configurar el FloatingActionButton
     */
    private fun setupFab() {
        binding.fabCreateFolder.setOnClickListener {
            // TODO: Mostrar diálogo para crear carpeta
            showCreateFolderDialog()
        }
    }
    
    /**
     * Observar los cambios en el ViewModel
     */
    private fun observeViewModel() {
        // Observar lista de archivos
        viewModel.filesList.observe(this, Observer { files ->
            binding.swipeRefresh.isRefreshing = false
            
            if (files.isEmpty()) {
                showEmptyState()
            } else {
                showFilesList(files)
            }
        })
        
        // Observar estado de carga
        viewModel.isLoading.observe(this, Observer { isLoading ->
            if (isLoading) {
                showLoadingState()
            }
        })
        
        // Observar errores
        viewModel.error.observe(this, Observer { errorMessage ->
            binding.swipeRefresh.isRefreshing = false
            if (errorMessage.isNotEmpty()) {
                Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
            }
        })
        
        // Observar directorio actual
        viewModel.currentDirectory.observe(this, Observer { directory ->
            updateBreadcrumb(directory)
            binding.toolbar.title = directory.name
        })
    }
    
    /**
     * Cargar directorio inicial
     */
    private fun loadInitialDirectory() {
        val initialPath = intent.getStringExtra(EXTRA_INITIAL_PATH) 
            ?: Environment.getExternalStorageDirectory().absolutePath
        
        viewModel.navigateToDirectory(File(initialPath))
    }
    
    /**
     * Manejar click en un archivo/carpeta
     */
    private fun onFileItemClick(fileItem: FileItem) {
        if (fileItem.isDirectory) {
            // Navegar a la carpeta
            viewModel.navigateToDirectory(File(fileItem.path))
        } else {
            // Abrir el archivo
            openFile(fileItem)
        }
    }
    
    /**
     * Manejar long click en un archivo/carpeta
     */
    private fun onFileItemLongClick(fileItem: FileItem): Boolean {
        showFileMenu(fileItem)
        return true
    }
    
    /**
     * Abrir un archivo según su tipo
     */
    private fun openFile(fileItem: FileItem) {
        // Agregar al historial de archivos recientes
        viewModel.addToRecent(File(fileItem.path))
        
        when (fileItem.fileType) {
            com.ipn.escom.gestorarchivos.models.FileType.TEXT -> {
                openTextFile(fileItem)
            }
            com.ipn.escom.gestorarchivos.models.FileType.IMAGE -> {
                openImageFile(fileItem)
            }
            else -> {
                // Intentar abrir con aplicación externa
                viewModel.openWithExternalApp(this, fileItem)
            }
        }
    }
    
    /**
     * Abrir archivo de texto
     */
    private fun openTextFile(fileItem: FileItem) {
        val intent = Intent(this, TextViewerActivity::class.java).apply {
            putExtra(TextViewerActivity.EXTRA_FILE_PATH, fileItem.path)
            putExtra(TextViewerActivity.EXTRA_FILE_NAME, fileItem.name)
        }
        startActivity(intent)
    }
    
    /**
     * Abrir archivo de imagen
     */
    private fun openImageFile(fileItem: FileItem) {
        val intent = Intent(this, ImageViewerActivity::class.java).apply {
            putExtra(ImageViewerActivity.EXTRA_FILE_PATH, fileItem.path)
            putExtra(ImageViewerActivity.EXTRA_FILE_NAME, fileItem.name)
        }
        startActivity(intent)
    }
    
    /**
     * Mostrar menú contextual para un archivo
     */
    private fun showFileMenu(fileItem: FileItem) {
        // TODO: Implementar menú contextual con opciones
        // (copiar, mover, eliminar, renombrar, agregar a favoritos, etc.)
    }
    
    /**
     * Mostrar diálogo para crear carpeta
     */
    private fun showCreateFolderDialog() {
        // TODO: Implementar diálogo para crear carpeta
    }
    
    /**
     * Actualizar el breadcrumb con la ruta actual
     */
    private fun updateBreadcrumb(directory: File) {
        // TODO: Implementar breadcrumb navegable
        binding.breadcrumbContainer.removeAllViews()
        // Agregar elementos del breadcrumb dinámicamente
    }
    
    /**
     * Mostrar estado de carga
     */
    private fun showLoadingState() {
        binding.recyclerViewFiles.visibility = View.GONE
        binding.emptyState.visibility = View.GONE
        binding.loadingState.visibility = View.VISIBLE
    }
    
    /**
     * Mostrar lista de archivos
     */
    private fun showFilesList(files: List<FileItem>) {
        binding.loadingState.visibility = View.GONE
        binding.emptyState.visibility = View.GONE
        binding.recyclerViewFiles.visibility = View.VISIBLE
        
        adapter.submitList(files)
    }
    
    /**
     * Mostrar estado vacío
     */
    private fun showEmptyState() {
        binding.loadingState.visibility = View.GONE
        binding.recyclerViewFiles.visibility = View.GONE
        binding.emptyState.visibility = View.VISIBLE
    }
    
    /**
     * Manejar el botón de retroceso
     */
    override fun onBackPressed() {
        if (!viewModel.navigateUp()) {
            super.onBackPressed()
        }
    }
    
    /**
     * Manejar resultado de permisos
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        if (PermissionUtils.onRequestPermissionsResult(requestCode, permissions, grantResults)) {
            loadInitialDirectory()
        } else {
            Toast.makeText(this, R.string.permission_denied, Toast.LENGTH_LONG).show()
            finish()
        }
    }
    
    companion object {
        const val EXTRA_INITIAL_PATH = "extra_initial_path"
    }
}
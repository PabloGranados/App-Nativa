package com.ipn.escom.gestorarchivos.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.ipn.escom.gestorarchivos.GestorArchivosApplication
import com.ipn.escom.gestorarchivos.databinding.FragmentRecentFilesBinding
import com.ipn.escom.gestorarchivos.ui.adapters.RecentFilesAdapter

/**
 * Fragmento que muestra los archivos recientes del usuario
 */
class RecentFilesFragment : Fragment() {
    
    private var _binding: FragmentRecentFilesBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory((requireActivity().application as GestorArchivosApplication).repository)
    }
    
    private lateinit var adapter: RecentFilesAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecentFilesBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        observeViewModel()
        setupSwipeRefresh()
    }
    
    /**
     * Configurar el RecyclerView
     */
    private fun setupRecyclerView() {
        adapter = RecentFilesAdapter { recentFile ->
            // Manejar click en archivo reciente
            // TODO: Implementar navegación al archivo
        }
        
        binding.recyclerViewRecent.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@RecentFilesFragment.adapter
        }
    }
    
    /**
     * Configurar SwipeRefreshLayout
     */
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            refreshData()
        }
    }
    
    /**
     * Observar los cambios en el ViewModel
     */
    private fun observeViewModel() {
        // Obtener el repositorio y observar los archivos recientes
        val repository = (requireActivity().application as GestorArchivosApplication).repository
        
        repository.getAllRecent().observe(viewLifecycleOwner, Observer { recentFiles ->
            binding.swipeRefresh.isRefreshing = false
            
            if (recentFiles.isEmpty()) {
                showEmptyState()
            } else {
                showRecentFiles(recentFiles)
            }
        })
    }
    
    /**
     * Refrescar los datos
     */
    private fun refreshData() {
        viewModel.refreshData()
    }
    
    /**
     * Mostrar estado vacío
     */
    private fun showEmptyState() {
        binding.recyclerViewRecent.visibility = View.GONE
        binding.emptyState.visibility = View.VISIBLE
    }
    
    /**
     * Mostrar lista de archivos recientes
     */
    private fun showRecentFiles(recentFiles: List<com.ipn.escom.gestorarchivos.data.entities.RecentFile>) {
        binding.emptyState.visibility = View.GONE
        binding.recyclerViewRecent.visibility = View.VISIBLE
        adapter.submitList(recentFiles)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    
    companion object {
        fun newInstance(): RecentFilesFragment {
            return RecentFilesFragment()
        }
    }
}
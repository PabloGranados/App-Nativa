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
import com.ipn.escom.gestorarchivos.databinding.FragmentFavoritesBinding
import com.ipn.escom.gestorarchivos.ui.adapters.FavoriteFilesAdapter

/**
 * Fragmento que muestra los archivos favoritos del usuario
 */
class FavoritesFragment : Fragment() {
    
    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory((requireActivity().application as GestorArchivosApplication).repository)
    }
    
    private lateinit var adapter: FavoriteFilesAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        observeViewModel()
    }
    
    /**
     * Configurar el RecyclerView
     */
    private fun setupRecyclerView() {
        adapter = FavoriteFilesAdapter { favoriteFile ->
            // Manejar click en archivo favorito
            // TODO: Implementar navegación al archivo
        }
        
        binding.recyclerViewFavorites.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@FavoritesFragment.adapter
        }
    }
    
    /**
     * Observar los cambios en el ViewModel
     */
    private fun observeViewModel() {
        // Obtener el repositorio y observar los favoritos
        val repository = (requireActivity().application as GestorArchivosApplication).repository
        
        repository.getAllFavorites().observe(viewLifecycleOwner, Observer { favorites ->
            if (favorites.isEmpty()) {
                showEmptyState()
            } else {
                showFavorites(favorites)
            }
        })
    }
    
    /**
     * Mostrar estado vacío
     */
    private fun showEmptyState() {
        binding.recyclerViewFavorites.visibility = View.GONE
        binding.emptyState.visibility = View.VISIBLE
    }
    
    /**
     * Mostrar lista de favoritos
     */
    private fun showFavorites(favorites: List<com.ipn.escom.gestorarchivos.data.entities.FavoriteFile>) {
        binding.emptyState.visibility = View.GONE
        binding.recyclerViewFavorites.visibility = View.VISIBLE
        adapter.submitList(favorites)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    
    companion object {
        fun newInstance(): FavoritesFragment {
            return FavoritesFragment()
        }
    }
}
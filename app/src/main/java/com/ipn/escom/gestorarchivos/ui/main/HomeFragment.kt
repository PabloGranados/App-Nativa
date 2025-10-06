package com.ipn.escom.gestorarchivos.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.ipn.escom.gestorarchivos.GestorArchivosApplication
import com.ipn.escom.gestorarchivos.databinding.FragmentHomeBinding
import com.ipn.escom.gestorarchivos.ui.explorer.FileExplorerActivity
import com.ipn.escom.gestorarchivos.utils.PermissionUtils

/**
 * Fragmento principal que muestra el home de la aplicación
 * Incluye accesos rápidos y estadísticas básicas
 */
class HomeFragment : Fragment() {
    
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory((requireActivity().application as GestorArchivosApplication).repository)
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupClickListeners()
        loadContent()
    }
    
    /**
     * Configurar los listeners de click para las tarjetas de acceso rápido
     */
    private fun setupClickListeners() {
        binding.cardExplorer.setOnClickListener {
            openFileExplorer()
        }
        
        binding.cardFavorites.setOnClickListener {
            navigateToFavorites()
        }
        
        binding.cardRecent.setOnClickListener {
            navigateToRecent()
        }
    }
    
    /**
     * Cargar el contenido del fragmento
     */
    private fun loadContent() {
        // Verificar permisos y mostrar estado correspondiente
        if (PermissionUtils.hasStoragePermission(requireContext())) {
            showMainContent()
        } else {
            showPermissionRequired()
        }
    }
    
    /**
     * Mostrar el contenido principal
     */
    private fun showMainContent() {
        binding.permissionLayout.visibility = View.GONE
        binding.mainContent.visibility = View.VISIBLE
        
        // Cargar estadísticas
        viewModel.getAppStats()
    }
    
    /**
     * Mostrar mensaje de permisos requeridos
     */
    private fun showPermissionRequired() {
        binding.mainContent.visibility = View.GONE
        binding.permissionLayout.visibility = View.VISIBLE
        
        binding.btnGrantPermission.setOnClickListener {
            PermissionUtils.requestStoragePermission(requireActivity())
        }
    }
    
    /**
     * Abrir el explorador de archivos
     */
    private fun openFileExplorer() {
        if (PermissionUtils.hasStoragePermission(requireContext())) {
            val intent = Intent(requireContext(), FileExplorerActivity::class.java)
            startActivity(intent)
        } else {
            PermissionUtils.requestStoragePermission(requireActivity())
        }
    }
    
    /**
     * Navegar al fragmento de favoritos
     */
    private fun navigateToFavorites() {
        parentFragmentManager.beginTransaction()
            .replace(binding.root.id, FavoritesFragment.newInstance())
            .addToBackStack(null)
            .commit()
    }
    
    /**
     * Navegar al fragmento de archivos recientes
     */
    private fun navigateToRecent() {
        parentFragmentManager.beginTransaction()
            .replace(binding.root.id, RecentFilesFragment.newInstance())
            .addToBackStack(null)
            .commit()
    }
    
    override fun onResume() {
        super.onResume()
        // Recargar contenido al volver al fragmento
        loadContent()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    
    companion object {
        fun newInstance(): HomeFragment {
            return HomeFragment()
        }
    }
}
package com.ipn.escom.gestorarchivos.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import com.google.android.material.navigation.NavigationView
import com.ipn.escom.gestorarchivos.GestorArchivosApplication
import com.ipn.escom.gestorarchivos.R
import com.ipn.escom.gestorarchivos.databinding.ActivityMainBinding
import com.ipn.escom.gestorarchivos.ui.explorer.FileExplorerActivity
import com.ipn.escom.gestorarchivos.ui.settings.SettingsActivity
import com.ipn.escom.gestorarchivos.utils.PermissionUtils

/**
 * Actividad principal que contiene el navigation drawer y maneja la navegación
 * entre las diferentes secciones de la aplicación
 */
class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var drawerToggle: ActionBarDrawerToggle
    
    // ViewModel para manejar la lógica de la actividad principal
    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory((application as GestorArchivosApplication).repository)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Configurar ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupNavigationDrawer()
        setupFab()
        
        // Verificar permisos al inicio
        checkPermissions()
        
        // Cargar el fragmento inicial si es la primera vez
        if (savedInstanceState == null) {
            loadInitialFragment()
        }
    }
    
    /**
     * Configurar la toolbar
     */
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeButtonEnabled(true)
    }
    
    /**
     * Configurar el Navigation Drawer
     */
    private fun setupNavigationDrawer() {
        drawerToggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.navigation_home,
            R.string.navigation_home
        )
        
        binding.drawerLayout.addDrawerListener(drawerToggle)
        binding.navView.setNavigationItemSelectedListener(this)
        
        // Marcar el elemento "Inicio" como seleccionado por defecto
        binding.navView.setCheckedItem(R.id.nav_home)
    }
    
    /**
     * Configurar el FloatingActionButton
     */
    private fun setupFab() {
        binding.fabCreateFolder.setOnClickListener {
            // Abrir el explorador de archivos para crear una carpeta
            openFileExplorer()
        }
    }
    
    /**
     * Verificar y solicitar permisos necesarios
     */
    private fun checkPermissions() {
        if (!PermissionUtils.hasStoragePermission(this)) {
            PermissionUtils.requestStoragePermission(this)
        }
    }
    
    /**
     * Cargar el fragmento inicial (Home)
     */
    private fun loadInitialFragment() {
        loadFragment(HomeFragment.newInstance())
        binding.toolbar.title = getString(R.string.navigation_home)
    }
    
    /**
     * Cargar un fragmento en el contenedor principal
     */
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.nav_host_fragment, fragment)
            .commit()
    }
    
    /**
     * Manejar la selección de elementos del navigation drawer
     */
    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> {
                loadFragment(HomeFragment.newInstance())
                binding.toolbar.title = getString(R.string.navigation_home)
            }
            
            R.id.nav_explorer -> {
                openFileExplorer()
            }
            
            R.id.nav_favorites -> {
                loadFragment(FavoritesFragment.newInstance())
                binding.toolbar.title = getString(R.string.navigation_favorites)
            }
            
            R.id.nav_recent -> {
                loadFragment(RecentFilesFragment.newInstance())
                binding.toolbar.title = getString(R.string.navigation_recent)
            }
            
            R.id.nav_settings -> {
                openSettings()
            }
            
            R.id.nav_theme_ipn -> {
                viewModel.setTheme(MainViewModel.Theme.IPN)
                recreate() // Recrear la actividad para aplicar el tema
            }
            
            R.id.nav_theme_escom -> {
                viewModel.setTheme(MainViewModel.Theme.ESCOM)
                recreate() // Recrear la actividad para aplicar el tema
            }
        }
        
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }
    
    /**
     * Abrir el explorador de archivos
     */
    private fun openFileExplorer() {
        if (PermissionUtils.hasStoragePermission(this)) {
            val intent = Intent(this, FileExplorerActivity::class.java)
            startActivity(intent)
        } else {
            PermissionUtils.requestStoragePermission(this)
        }
    }
    
    /**
     * Abrir la configuración
     */
    private fun openSettings() {
        val intent = Intent(this, SettingsActivity::class.java)
        startActivity(intent)
    }
    
    /**
     * Manejar el botón de retroceso
     */
    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
    
    /**
     * Sincronizar el estado del drawer toggle
     */
    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        drawerToggle.syncState()
    }
    
    /**
     * Manejar el resultado de solicitudes de permisos
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        if (PermissionUtils.onRequestPermissionsResult(requestCode, permissions, grantResults)) {
            // Permisos concedidos, actualizar la UI si es necesario
            viewModel.refreshData()
        }
    }
    
    /**
     * Manejar el resultado de actividades
     */
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (PermissionUtils.onActivityResult(requestCode, resultCode, data)) {
            // Permisos concedidos desde configuración, actualizar la UI
            viewModel.refreshData()
        }
    }
}
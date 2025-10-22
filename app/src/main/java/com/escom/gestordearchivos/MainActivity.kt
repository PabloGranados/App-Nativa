package com.escom.gestordearchivos

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.escom.gestordearchivos.domain.FileItem
import com.escom.gestordearchivos.ui.screens.FileExplorerScreen
import com.escom.gestordearchivos.ui.screens.FileViewerScreen
import com.escom.gestordearchivos.ui.theme.AppTheme
import com.escom.gestordearchivos.ui.theme.FileManagerTheme
import com.escom.gestordearchivos.ui.theme.ThemeMode
import com.escom.gestordearchivos.utils.PermissionUtils
import com.escom.gestordearchivos.viewmodel.FileManagerViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.MultiplePermissionsState
import com.google.accompanist.permissions.rememberMultiplePermissionsState

class MainActivity : ComponentActivity() {

    // Launcher para solicitar MANAGE_EXTERNAL_STORAGE en Android 11+
    private val manageStorageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        // Verificar si se otorgaron los permisos después de volver
        recreate()
    }

    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var currentTheme by remember { mutableStateOf(AppTheme.GUINDA_IPN) }
            var themeMode by remember { mutableStateOf(ThemeMode.SYSTEM) }

            FileManagerTheme(
                selectedTheme = currentTheme,
                themeMode = themeMode
            ) {
                val hasStoragePermission = PermissionUtils.hasStoragePermissions(this)

                if (hasStoragePermission) {
                    FileManagerApp(
                        onToggleTheme = {
                            currentTheme = when (currentTheme) {
                                AppTheme.GUINDA_IPN -> AppTheme.AZUL_ESCOM
                                AppTheme.AZUL_ESCOM -> AppTheme.GUINDA_IPN
                            }
                        },
                        onToggleThemeMode = {
                            themeMode = when (themeMode) {
                                ThemeMode.SYSTEM -> ThemeMode.LIGHT
                                ThemeMode.LIGHT -> ThemeMode.DARK
                                ThemeMode.DARK -> ThemeMode.SYSTEM
                            }
                        },
                        currentThemeMode = themeMode
                    )
                } else {
                    PermissionRequestScreen(
                        onRequestPermissions = {
                            if (PermissionUtils.canRequestManageStorage()) {
                                requestManageStoragePermission()
                            }
                        }
                    )
                }
            }
        }
    }

    /**
     * Solicita el permiso MANAGE_EXTERNAL_STORAGE para Android 11+
     */
    private fun requestManageStoragePermission() {
        val intent = PermissionUtils.createManageStorageIntent(this)
        manageStorageLauncher.launch(intent)
    }
}

/**
 * Aplicación principal con navegación
 */
@Composable
fun FileManagerApp(
    onToggleTheme: () -> Unit,
    onToggleThemeMode: () -> Unit,
    currentThemeMode: ThemeMode,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    var selectedFile by remember { mutableStateOf<FileItem?>(null) }

    NavHost(
        navController = navController,
        startDestination = "explorer",
        modifier = modifier
    ) {
        composable("explorer") {
            FileExplorerScreen(
                onNavigateToViewer = { fileItem ->
                    selectedFile = fileItem
                    navController.navigate("viewer")
                },
                onToggleTheme = onToggleTheme,
                onToggleThemeMode = onToggleThemeMode,
                currentThemeMode = currentThemeMode
            )
        }

        composable("viewer") {
            selectedFile?.let { file ->
                FileViewerScreen(
                    fileItem = file,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

/**
 * Pantalla para solicitar permisos
 */
@Composable
fun PermissionRequestScreen(
    onRequestPermissions: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Permisos necesarios",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = PermissionUtils.getPermissionRationale(),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Mostrar permisos requeridos
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Permisos requeridos:",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    PermissionUtils.getPermissionDescriptions().forEach { (permission, description) ->
                        Text(
                            text = "• $description",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onRequestPermissions,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "Otorgar permisos",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

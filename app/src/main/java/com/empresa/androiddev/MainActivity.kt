package com.empresa.androiddev

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.empresa.androiddev.data.DatabaseProvider
import com.empresa.androiddev.data.ReminderRepositoryImpl
import com.empresa.androiddev.data.UserPreferencesRepository
import com.empresa.androiddev.data.auth.AuthRepository
import com.empresa.androiddev.data.remote.FirestoreReminderDataSource
import com.empresa.androiddev.ui.screens.ReminderDetailScreen
import com.empresa.androiddev.ui.screens.ReminderFormScreen
import com.empresa.androiddev.ui.screens.ReminderFormViewModel
import com.empresa.androiddev.ui.screens.ReminderListScreen
import com.empresa.androiddev.ui.screens.ReminderListViewModel
import com.empresa.androiddev.ui.screens.UserPreferencesViewModel
import com.empresa.androiddev.ui.screens.auth.AuthScreen
import com.empresa.androiddev.ui.screens.auth.AuthUiState
import com.empresa.androiddev.ui.screens.auth.AuthViewModel
import com.empresa.androiddev.ui.theme.AndroidDevTheme
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "user_preferences")

class MainActivity : ComponentActivity() {
    private lateinit var connectivityManager: ConnectivityManager
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    private val localNetworkPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) recreate()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (
            Build.VERSION.SDK_INT >= 37 &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_LOCAL_NETWORK
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            localNetworkPermissionLauncher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }

        val database = DatabaseProvider.getDatabase(applicationContext)
        val reminderDao = database.reminderDao()
        val authRepository = AuthRepository()
        val remoteDataSource = FirestoreReminderDataSource()

        val repository = ReminderRepositoryImpl(
            dao = reminderDao,
            remoteDataSource = remoteDataSource,
            authRepository = authRepository
        )

        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                lifecycleScope.launch {
                    repository.syncPendingReminders()
                }
            }
        }
        networkCallback = callback
        connectivityManager.registerDefaultNetworkCallback(callback)

        val userPreferencesRepository = UserPreferencesRepository(dataStore)
        val userPreferencesViewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(UserPreferencesViewModel::class.java)) {
                        @Suppress("UNCHECKED_CAST")
                        return UserPreferencesViewModel(userPreferencesRepository) as T
                    }
                    throw IllegalArgumentException("ViewModel desconocido")
                }
            }
        )[UserPreferencesViewModel::class.java]

        val authViewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                        @Suppress("UNCHECKED_CAST")
                        return AuthViewModel(authRepository, reminderDao) as T
                    }
                    throw IllegalArgumentException("ViewModel desconocido")
                }
            }
        )[AuthViewModel::class.java]

        setContent {
            val userPreferences by userPreferencesViewModel.userPreferences.collectAsStateWithLifecycle()
            val authState by authViewModel.uiState.collectAsStateWithLifecycle()

            AndroidDevTheme(darkTheme = userPreferences.isDarkMode) {
                when (val state = authState) {
                    is AuthUiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }

                    is AuthUiState.Unauthenticated, is AuthUiState.Error -> {
                        AuthScreen(
                            uiState = state,
                            onLogin = { email, pass -> authViewModel.login(email, pass) },
                            onRegister = { email, pass -> authViewModel.register(email, pass) }
                        )
                    }

                    is AuthUiState.Authenticated -> {
                        // Sincroniza Firestore -> Room apenas se autentica o cambia de usuario
                        LaunchedEffect(state.uid) {
                            repository.syncPendingReminders()
                            repository.startCloudSync()
                        }

                        val navController = rememberNavController()

                        NavHost(
                            navController = navController,
                            startDestination = "list"
                        ) {
                            composable("create") {
                                val formViewModel = remember {
                                    ReminderFormViewModel(repository)
                                }
                                ReminderFormScreen(
                                    viewModel = formViewModel,
                                    onGuardarExito = { navController.popBackStack() },
                                    onVolver = { navController.popBackStack() }
                                )
                            }
                            composable("detail/{id}") { backStackEntry ->
                                val reminderId = backStackEntry.arguments?.getString("id").orEmpty()
                                ReminderDetailScreen(
                                    reminderId = reminderId,
                                    repository = repository,
                                    onVolver = { navController.popBackStack() }
                                )
                            }
                            composable("list") {
                                val viewModel = remember {
                                    ReminderListViewModel(
                                        repository,
                                        userPreferencesViewModel.userPreferences
                                    )
                                }
                                ReminderListScreen(
                                    viewModel = viewModel,
                                    onCrearRecordatorio = { navController.navigate("create") },
                                    onRecordatorioClick = { id -> navController.navigate("detail/$id") },
                                    userPreferences = userPreferences,
                                    onDarkModeChange = userPreferencesViewModel::setDarkMode,
                                    onShowCompletedChange = userPreferencesViewModel::setShowCompleted,
                                    onSortOrderChange = userPreferencesViewModel::setSortOrder,
                                    onLogout = { authViewModel.logout() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        networkCallback?.let { callback ->
            connectivityManager.unregisterNetworkCallback(callback)
        }
        super.onDestroy()
    }
}
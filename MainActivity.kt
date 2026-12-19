package com.garagepro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import android.net.Uri
import com.garagepro.app.data.AppDatabase
import com.garagepro.app.ui.Vm
import com.garagepro.app.ui.camera.CameraScreen
import com.garagepro.app.ui.screens.ConsumableEditScreen
import com.garagepro.app.ui.screens.ConsumablesScreen
import com.garagepro.app.ui.screens.VehicleDetailScreen
import com.garagepro.app.ui.screens.VehiclesScreen
import com.garagepro.app.ui.theme.GarageProTheme

val vmFactory = viewModelFactory {
    initializer {
        Vm(this[APPLICATION_KEY]!! as android.app.Application)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppDatabase.get(this)
        setContent {
            GarageProTheme {
                App()
            }
        }
    }
}

@Composable
fun App() {
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val showBar = route == "vehicles" || route == "consumables"

    Scaffold(
        bottomBar = {
            if (showBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = route == "vehicles",
                        onClick = {
                            nav.navigate("vehicles") {
                                popUpTo("vehicles") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Build, contentDescription = null) },
                        label = { Text("Техника") }
                    )
                    NavigationBarItem(
                        selected = route == "consumables",
                        onClick = {
                            nav.navigate("consumables") {
                                popUpTo("vehicles") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Inventory, contentDescription = null) },
                        label = { Text("Склад") }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "vehicles",
            modifier = Modifier.padding(padding)
        ) {
            composable("vehicles") {
                VehiclesScreen(
                    onOpenVehicle = { id -> nav.navigate("vehicle/$id") }
                )
            }
            composable("vehicle/{vehicleId}") { entry ->
                VehicleDetailScreen(
                    vehicleId = entry.arguments?.getString("vehicleId")?.toLongOrNull() ?: 0L,
                    onBack = { nav.popBackStack() }
                )
            }
            composable("consumables") {
                ConsumablesScreen(
                    onAddManual = { nav.navigate("consumable_edit") },
                    onScanLabel = { nav.navigate("camera") },
                    onEdit = { id -> nav.navigate("consumable_edit?consumableId=$id") }
                )
            }
            composable(
                route = "consumable_edit?consumableId={consumableId}&ocr={ocr}",
                arguments = listOf(
                    navArgument("consumableId") { defaultValue = "" },
                    navArgument("ocr") { defaultValue = "" }
                )
            ) { entry ->
                val ocr = entry.arguments?.getString("ocr").orEmpty()
                ConsumableEditScreen(
                    consumableId = entry.arguments?.getString("consumableId")
                        ?.toLongOrNull()?.takeIf { it > 0 },
                    ocrJson = ocr.ifEmpty { null },
                    onBack = { nav.popBackStack() }
                )
            }
            composable("camera") {
                CameraScreen(
                    onParsed = { json ->
                        nav.navigate("consumable_edit?ocr=${Uri.encode(json)}") {
                            popUpTo("consumables")
                        }
                    },
                    onBack = { nav.popBackStack() }
                )
            }
        }
    }
}

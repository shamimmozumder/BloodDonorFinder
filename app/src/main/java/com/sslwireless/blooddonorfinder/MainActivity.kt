
package com.sslwireless.blooddonorfinder

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.gson.Gson
import com.sslwireless.blooddonorfinder.models.DonorListResponse
import com.sslwireless.blooddonorfinder.ui.screens.DonorListScreen
import com.sslwireless.blooddonorfinder.ui.screens.DonorDetailsScreen
import com.sslwireless.blooddonorfinder.ui.screens.SplashScreen
import com.sslwireless.blooddonorfinder.ui.screens.FilterScreen
import com.sslwireless.blooddonorfinder.ui.screens.FilterResultScreen
import com.sslwireless.blooddonorfinder.viewmodel.DonorViewModel
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
class MainActivity : ComponentActivity() {

    // Internet connection state
    private val internetAvailable = mutableStateOf(false)

    private lateinit var connectivityManager: ConnectivityManager

    private val networkCallback =
        object : ConnectivityManager.NetworkCallback() {

            override fun onAvailable(network: Network) {
                checkInternetConnection()
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                val hasInternet =
                    networkCapabilities.hasCapability(
                        NetworkCapabilities.NET_CAPABILITY_INTERNET
                    ) &&
                            networkCapabilities.hasCapability(
                                NetworkCapabilities.NET_CAPABILITY_VALIDATED
                            )

                internetAvailable.value = hasInternet
            }

            override fun onLost(network: Network) {
                checkInternetConnection()
            }
        }

    private fun checkInternetConnection() {

        val network = connectivityManager.activeNetwork

        val capabilities =
            connectivityManager.getNetworkCapabilities(network)

        internetAvailable.value =
            capabilities?.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_INTERNET
            ) == true &&
                    capabilities.hasCapability(
                        NetworkCapabilities.NET_CAPABILITY_VALIDATED
                    )
    }

    override fun onStart() {
        super.onStart()

        connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        checkInternetConnection()

        try {
            connectivityManager.registerDefaultNetworkCallback(networkCallback)
        } catch (e: Exception) {
            checkInternetConnection()
        }
    }

    override fun onStop() {
        super.onStop()

        try {
            connectivityManager.unregisterNetworkCallback(networkCallback)
        } catch (e: Exception) {
            // Callback may already be unregistered
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(null)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        window.statusBarColor = android.graphics.Color.rgb(180, 0, 20)
        window.navigationBarColor = android.graphics.Color.WHITE

        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = true
        }

        setContent {

            val navController = rememberNavController()

            // Same ViewModel for FilterScreen and FilterResultScreen
            val sharedDonorViewModel: DonorViewModel = viewModel(
                viewModelStoreOwner = this@MainActivity
            )

            // Selected blood groups coming from DonorListScreen
            var initialSelectedBloodGroups by rememberSaveable(
                stateSaver = listSaver<Set<String>, String>(
                    save = { it.toList() },
                    restore = { it.toSet() }
                )
            ) {
                mutableStateOf(emptySet<String>())
            }

            val backStackEntry = navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry.value?.destination?.route

            BackHandler(enabled = currentRoute == "donor_list") {
                finishAndRemoveTask()
            }

            NavHost(
                navController = navController,
                startDestination = "splash"
            ) {

                // Splash Screen
                composable("splash") {

                    SplashScreen()

                    LaunchedEffect(Unit) {
                        delay(3000)

                        navController.navigate("donor_list") {
                            popUpTo("splash") {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }

                // Donor List Screen
                composable("donor_list") {

                    DonorListScreen(
                        onDonorClick = { donor ->

                            val donorJson = Gson().toJson(donor)
                            val encodedDonor = Uri.encode(donorJson)

                            navController.navigate("donor_details/$encodedDonor")
                        },

                        onFilterClick = { selectedGroups ->

                            // Save selected groups from DonorListScreen
                            initialSelectedBloodGroups = selectedGroups

                            navController.navigate("filter")
                        }
                    )
                }

                // Filter Screen
                composable("filter") {

                    FilterScreen(
                        onBackClick = {
                            navController.popBackStack()
                        },

                        onApply = { criteria ->

                            sharedDonorViewModel.applyFilters(criteria)

                            navController.navigate("filter_result")
                        },

                        initialSelectedBloodGroups = initialSelectedBloodGroups
                    )
                }

                // Filter Result Screen
                composable("filter_result") {

                    FilterResultScreen(
                        onDonorClick = { donor ->

                            val donorJson = Gson().toJson(donor)
                            val encodedDonor = Uri.encode(donorJson)

                            navController.navigate("donor_details/$encodedDonor")
                        }
                    )
                }

                // Donor Details Screen
                composable(
                    route = "donor_details/{donorJson}",
                    arguments = listOf(
                        navArgument("donorJson") {
                            type = NavType.StringType
                        }
                    )
                ) { entry ->

                    val donorJson = entry.arguments?.getString("donorJson")

                    val donor = Gson().fromJson(
                        donorJson,
                        DonorListResponse.Data.DonorData::class.java
                    )

                    DonorDetailsScreen(
                        donor = donor,
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            // Global Internet Connection Dialog
            if (!internetAvailable.value) {

                AlertDialog(
                    onDismissRequest = {
                        // Dialog cannot be dismissed manually
                    },

                    title = {
                        Text(text = "No Internet Connection")
                    },

                    text = {
                        Text(
                            text = "Please check your internet connection and try again."
                        )
                    },

                    confirmButton = {
                        TextButton(
                            onClick = {
                                checkInternetConnection()
                            }
                        ) {
                            Text(text = "Retry")
                        }
                    },

                    properties = DialogProperties(
                        dismissOnBackPress = false,
                        dismissOnClickOutside = false
                    )
                )
            }
        }
    }
}

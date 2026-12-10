
package com.sslwireless.blooddonorfinder.ui.screens

import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sslwireless.blooddonorfinder.models.DonorListResponse
import com.sslwireless.blooddonorfinder.viewmodel.DonorViewModel

private val ResultHeaderRed = Color(0xFFD5001C)

@Composable
fun FilterResultScreen(
    onDonorClick: (DonorListResponse.Data.DonorData) -> Unit
) {

    // Same Activity-scoped ViewModel
    val context = LocalContext.current

    val donorViewModel: DonorViewModel = viewModel(
        viewModelStoreOwner = context as ComponentActivity
    )

    val filteredDonors by donorViewModel.filteredDonors.collectAsState()
    val isLoading by donorViewModel.isLoading.collectAsState()
    val isFiltering by donorViewModel.isFiltering.collectAsState()
    val loadError by donorViewModel.loadError.collectAsState()

    // Track filtering completion
    var hasStartedFiltering by remember {
        mutableStateOf(false)
    }

    var noDonorToastShown by remember {
        mutableStateOf(false)
    }

    // Show Toast only after filtering has completely finished
    LaunchedEffect(
        isFiltering,
        isLoading,
        filteredDonors,
        loadError
    ) {

        if (isFiltering) {
            hasStartedFiltering = true
        }

        if (
            hasStartedFiltering &&
            !isFiltering &&
            !isLoading &&
            !noDonorToastShown
        ) {

            if (!loadError && filteredDonors.isEmpty()) {

                Toast.makeText(
                    context,
                    "No donors found",
                    Toast.LENGTH_LONG
                ).show()

                noDonorToastShown = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .background(ResultHeaderRed),
            contentAlignment = Alignment.CenterStart
        ) {

            Text(
                text = "BLOOD FINDER",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        // Donor List
        when {

            // Loading
            (isFiltering || isLoading) && filteredDonors.isEmpty() -> {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "Loading donors...",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }

            // API Error
            loadError && filteredDonors.isEmpty() -> {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "Unable to load donors",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }

            // No Matching Donors
            !isFiltering &&
                    !isLoading &&
                    filteredDonors.isEmpty() -> {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "No donors found",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }

            // Show Matching Donors
            else -> {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 16.dp)
                ) {

                    items(filteredDonors) { donor ->

                        DonorItem(
                            donor = donor,
                            onClick = {
                                onDonorClick(donor)
                            }
                        )
                    }
                }
            }
        }
    }
}

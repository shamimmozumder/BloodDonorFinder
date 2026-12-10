
package com.sslwireless.blooddonorfinder.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sslwireless.blooddonorfinder.models.DonorListResponse
import com.sslwireless.blooddonorfinder.viewmodel.DonorViewModel
import kotlinx.coroutines.flow.collect

private val BloodRed = Color(0xFFD5001C)
private val LightGrey = Color(0xFFF3F3F3)
private val DividerGrey = Color(0xFFEAEAEA)
private val DepartmentGrey = Color(0xFF969BA3)

@Composable
fun DonorListScreen(
    onDonorClick: (DonorListResponse.Data.DonorData) -> Unit,
    onFilterClick: (Set<String>) -> Unit
) {

    // Multiple blood groups select এবং save করার জন্য
    var selectedGroups by rememberSaveable(
        stateSaver = listSaver<Set<String>, String>(
            save = { it.toList() },
            restore = { it.toSet() }
        )
    ) {
        mutableStateOf(setOf<String>())
    }

    val donorViewModel: DonorViewModel = viewModel()

    val donors by donorViewModel.donors.collectAsState()
    val isLoading by donorViewModel.isLoading.collectAsState()

    // কোনো group select না থাকলে সব donor দেখাবে
    // এক বা একাধিক group select থাকলে সেগুলোর donor দেখাবে
    val filteredDonors = if (selectedGroups.isEmpty()) {
        donors
    } else {
        donors.filter {
            it.bloodGroup in selectedGroups
        }
    }

    val listState = rememberLazyListState()

    // Automatically load next page when scrolling near the bottom
    LaunchedEffect(
        listState,
        filteredDonors.size,
        selectedGroups,
        isLoading
    ) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { lastVisibleIndex ->

            if (
                selectedGroups.isEmpty() &&
                !isLoading &&
                lastVisibleIndex != null &&
                lastVisibleIndex >= filteredDonors.size - 3
            ) {
                donorViewModel.loadNextPage()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // Header and Blood Group Selector
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {

            // Red Header Background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .background(BloodRed)
            )

            // Header Content
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 20.dp),

                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "BLOOD FINDER",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                // Filter option
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        onFilterClick(selectedGroups)
                    }
                ) {

                    Icon(
                        imageVector = Icons.Filled.FilterList,
                        contentDescription = "Filters",
                        tint = Color.White,
                        modifier = Modifier.size(25.dp)
                    )

                    Text(
                        text = "FILTERS",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }
            }

            // White Blood Group Selector Background
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.BottomCenter)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(
                            topStart = 32.dp,
                            bottomStart = 32.dp
                        )
                    ),

                color = Color.White,

                shape = RoundedCornerShape(
                    topStart = 32.dp,
                    bottomStart = 32.dp
                )
            ) {

                BloodGroupSelector(
                    selectedGroups = selectedGroups,
                    onGroupSelected = { group ->

                        // Selected থাকলে remove, না থাকলে add
                        selectedGroups = if (group in selectedGroups) {
                            selectedGroups - group
                        } else {
                            selectedGroups + group
                        }

                        // Group select থাকলে সব page-এর donor load করবে
                        if (selectedGroups.isNotEmpty()) {
                            donorViewModel.loadAllDonors()
                        }
                    }
                )
            }
        }

        // Donor List
        LazyColumn(
            state = listState,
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


@Composable
fun BloodGroupSelector(
    selectedGroups: Set<String>,
    onGroupSelected: (String) -> Unit
) {

    val bloodGroups = listOf(
        "A+", "O+", "B+", "AB+",
        "A-", "O-", "B-", "AB-"
    )

    Row(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp),

        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        bloodGroups.forEach { group ->

            val isSelected = group in selectedGroups

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = if (isSelected) {
                            BloodRed
                        } else {
                            LightGrey
                        },
                        shape = CircleShape
                    )
                    .clickable {
                        onGroupSelected(group)
                    },

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = group,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) {
                        Color.White
                    } else {
                        Color.Black
                    }
                )
            }
        }
    }
}


@Composable
fun DonorItem(
    donor: DonorListResponse.Data.DonorData,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .clickable {
                    onClick()
                }
                .padding(horizontal = 21.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            // Donor Blood Group Circle
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .border(
                        BorderStroke(0.7.dp, DividerGrey),
                        CircleShape
                    ),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = donor.bloodGroup ?: "",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            // Donor Name, Company and Department
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 15.dp)
            ) {

                // Donor Name
                Text(
                    text = donor.name ?: "",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    maxLines = 1
                )

                // Company Name
                Text(
                    text = donor.companyName ?: "",
                    fontSize = 12.sp,
                    color = Color.DarkGray,
                    maxLines = 1
                )

                // Department
                Text(
                    text = donor.department ?: "",
                    fontSize = 12.sp,
                    color = DepartmentGrey,
                    maxLines = 1
                )
            }

            // Call Icon Background
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = LightGrey,
                        shape = CircleShape
                    ),

                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Filled.Call,
                    contentDescription = "Call",
                    tint = Color.Black,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 21.dp)
                .height(1.dp)
                .background(DividerGrey)
        )
    }
}

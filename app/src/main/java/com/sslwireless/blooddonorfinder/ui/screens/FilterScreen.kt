
package com.sslwireless.blooddonorfinder.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sslwireless.blooddonorfinder.models.FilterCriteria
import com.sslwireless.blooddonorfinder.viewmodel.DonorViewModel

private val BloodRed = Color(0xFFD5001C)
private val HeaderGrey = Color(0xFFF5F5F5)
private val CircleGrey = Color(0xFFE0E0E0)
private val TextGrey = Color(0xFF6C7178)
private val TabGrey = Color(0xFFB0B0B0)
private val ChipGrey = Color(0xFFF0F0F0)

@Composable
fun FilterScreen(
    onBackClick: () -> Unit,
    onApply: (FilterCriteria) -> Unit = {},
    initialSelectedBloodGroups: Set<String> = emptySet()
) {

    val donorViewModel: DonorViewModel = viewModel()
    val resources by donorViewModel.resources.collectAsState()

    val companies = resources?.data?.companies.orEmpty()

    var selectedTab by rememberSaveable {
        mutableStateOf("BLOOD GROUP")
    }

    // Multiple selected blood groups
    var selectedGroups by rememberSaveable(
        stateSaver = listSaver<Set<String>, String>(
            save = { it.toList() },
            restore = { it.toSet() }
        )
    ) {
        mutableStateOf(initialSelectedBloodGroups)
    }

    // Multiple selected companies
    var selectedCompanies by rememberSaveable(
        stateSaver = listSaver<Set<String>, String>(
            save = { it.toList() },
            restore = { it.toSet() }
        )
    ) {
        mutableStateOf(emptySet())
    }

    // Multiple selected departments
    // Format: CompanyName|DepartmentName
    var selectedDepartments by rememberSaveable(
        stateSaver = listSaver<Set<String>, String>(
            save = { it.toList() },
            restore = { it.toSet() }
        )
    ) {
        mutableStateOf(emptySet())
    }

    // Single selected gender
    var selectedGender by rememberSaveable {
        mutableStateOf("")
    }

    // Expanded company
    var expandedCompany by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val isAnyFilterSelected =
        selectedGroups.isNotEmpty() ||
                selectedCompanies.isNotEmpty() ||
                selectedDepartments.isNotEmpty() ||
                selectedGender.isNotBlank()

    val bloodGroups = listOf(
        "A+", "O+", "B+",
        "AB+", "A-", "O-",
        "B-", "AB-"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderGrey)
                .padding(top = 16.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable {
                            onBackClick()
                        }
                )

                Text(
                    text = "Filter by",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }

            // Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
            ) {

                FilterTab(
                    title = "BLOOD GROUP",
                    selected = selectedTab == "BLOOD GROUP",
                    onClick = {
                        selectedTab = "BLOOD GROUP"
                    },
                    modifier = Modifier.weight(1f)
                )

                FilterTab(
                    title = "COMPANY",
                    selected = selectedTab == "COMPANY",
                    onClick = {
                        selectedTab = "COMPANY"
                    },
                    modifier = Modifier.weight(1f)
                )

                FilterTab(
                    title = "GENDER",
                    selected = selectedTab == "GENDER",
                    onClick = {
                        selectedTab = "GENDER"
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Main content
        when (selectedTab) {

            "BLOOD GROUP" -> {

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(
                            top = 40.dp,
                            start = 20.dp,
                            end = 20.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(40.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        bloodGroups.take(3).forEach { group ->

                            BloodGroupCircle(
                                group = group,
                                selected = group in selectedGroups,
                                onClick = {
                                    selectedGroups =
                                        if (group in selectedGroups) {
                                            selectedGroups - group
                                        } else {
                                            selectedGroups + group
                                        }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        bloodGroups.subList(3, 6).forEach { group ->

                            BloodGroupCircle(
                                group = group,
                                selected = group in selectedGroups,
                                onClick = {
                                    selectedGroups =
                                        if (group in selectedGroups) {
                                            selectedGroups - group
                                        } else {
                                            selectedGroups + group
                                        }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        bloodGroups.subList(6, 8).forEach { group ->

                            BloodGroupCircle(
                                group = group,
                                selected = group in selectedGroups,
                                onClick = {
                                    selectedGroups =
                                        if (group in selectedGroups) {
                                            selectedGroups - group
                                        } else {
                                            selectedGroups + group
                                        }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            "COMPANY" -> {

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            top = 24.dp,
                            start = 20.dp,
                            end = 20.dp
                        )
                ) {

                    companies.forEach { company ->

                        val companyName =
                            company.companyName.orEmpty().trim()

                        if (companyName.isNotBlank()) {

                            val isExpanded =
                                expandedCompany == companyName

                            val isSelected =
                                companyName in selectedCompanies

                            // Company row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                SelectionCircle(
                                    selected = isSelected,
                                    onClick = {
                                        selectedCompanies =
                                            if (isSelected) {
                                                selectedCompanies - companyName
                                            } else {
                                                selectedCompanies + companyName
                                            }
                                    }
                                )

                                Text(
                                    text = companyName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextGrey,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 14.dp)
                                        .clickable {
                                            selectedCompanies =
                                                if (isSelected) {
                                                    selectedCompanies - companyName
                                                } else {
                                                    selectedCompanies + companyName
                                                }
                                        }
                                )

                                Icon(
                                    imageVector = if (isExpanded) {
                                        Icons.Filled.KeyboardArrowUp
                                    } else {
                                        Icons.Filled.KeyboardArrowDown
                                    },
                                    contentDescription = "Expand departments",
                                    tint = TextGrey,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clickable {
                                            expandedCompany =
                                                if (isExpanded) {
                                                    null
                                                } else {
                                                    companyName
                                                }
                                        }
                                )
                            }

                            // Department list
                            if (isExpanded) {

                                Text(
                                    text = "Select Department",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextGrey,
                                    modifier = Modifier.padding(
                                        start = 34.dp,
                                        top = 8.dp,
                                        bottom = 12.dp
                                    )
                                )

                                val departments =
                                    company.departments.orEmpty()
                                        .filter {
                                            !it.departmentName.isNullOrBlank()
                                        }

                                departments.forEach { department ->

                                    val departmentName =
                                        department.departmentName.orEmpty().trim()

                                    val departmentKey =
                                        "$companyName|$departmentName"

                                    val isDepartmentSelected =
                                        departmentKey in selectedDepartments

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .padding(start = 34.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        SelectionCircle(
                                            selected = isDepartmentSelected,
                                            onClick = {
                                                selectedDepartments =
                                                    if (isDepartmentSelected) {
                                                        selectedDepartments - departmentKey
                                                    } else {
                                                        selectedDepartments + departmentKey
                                                    }
                                            }
                                        )

                                        Text(
                                            text = departmentName,
                                            fontSize = 14.sp,
                                            color = TextGrey,
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(start = 14.dp)
                                                .clickable {
                                                    selectedDepartments =
                                                        if (isDepartmentSelected) {
                                                            selectedDepartments - departmentKey
                                                        } else {
                                                            selectedDepartments + departmentKey
                                                        }
                                                }
                                        )
                                    }
                                }
                            }

                            Spacer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(CircleGrey)
                            )
                        }
                    }
                }
            }

            "GENDER" -> {

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(
                            top = 40.dp,
                            start = 20.dp,
                            end = 20.dp
                        )
                ) {

                    listOf("Male", "Female").forEach { gender ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            SelectionCircle(
                                selected = selectedGender == gender,
                                onClick = {
                                    selectedGender = gender
                                }
                            )

                            Text(
                                text = gender,
                                fontSize = 16.sp,
                                color = TextGrey,
                                modifier = Modifier
                                    .padding(start = 14.dp)
                                    .clickable {
                                        selectedGender = gender
                                    }
                            )
                        }
                    }
                }
            }
        }

        // Selected filters area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color.White)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 21.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            selectedGroups.forEach { group ->
                SelectedChip(group)
            }

            selectedCompanies.forEach { company ->
                SelectedChip(company)
            }

            // Show company name with department name
            selectedDepartments.forEach { departmentKey ->
                SelectedChip(
                    departmentKey.replaceFirst("|", " - ")
                )
            }

            if (selectedGender.isNotEmpty()) {
                SelectedChip(selectedGender)
            }
        }

        // Apply button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(
                    if (isAnyFilterSelected) BloodRed else Color(0xFFBDBDBD)
                )
                .clickable(
                    enabled = isAnyFilterSelected
                ) {

                    onApply(
                        FilterCriteria(
                            bloodGroups = selectedGroups,
                            companies = selectedCompanies,
                            departments = selectedDepartments,
                            gender = selectedGender
                        )
                    )
                },
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = "APPLY",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}


// Tab design
@Composable
private fun FilterTab(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable {
                onClick()
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {

        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) BloodRed else TabGrey
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    if (selected) BloodRed else Color.Transparent,
                    RoundedCornerShape(
                        topStart = 5.dp,
                        topEnd = 5.dp
                    )
                )
        )
    }
}


// Blood group circle
@Composable
private fun BloodGroupCircle(
    group: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {

        Box(
            modifier = Modifier
                .size(80.dp)
                .then(
                    if (selected) {
                        Modifier.background(
                            BloodRed,
                            CircleShape
                        )
                    } else {
                        Modifier.border(
                            0.5.dp,
                            CircleGrey,
                            CircleShape
                        )
                    }
                )
                .clickable {
                    onClick()
                },
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = group,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else TextGrey
            )
        }
    }
}


// Selection circle
@Composable
private fun SelectionCircle(
    selected: Boolean,
    onClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .size(22.dp)
            .border(
                width = 1.dp,
                color = if (selected) BloodRed else CircleGrey,
                shape = CircleShape
            )
            .clickable {
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {

        if (selected) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(
                        BloodRed,
                        CircleShape
                    )
            )
        }
    }
}


// Selected filter chip
@Composable
private fun SelectedChip(
    text: String
) {

    Box(
        modifier = Modifier
            .padding(end = 8.dp)
            .background(
                ChipGrey,
                RoundedCornerShape(30.dp)
            )
            .padding(
                horizontal = 14.dp,
                vertical = 9.dp
            ),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TextGrey
        )
    }
}

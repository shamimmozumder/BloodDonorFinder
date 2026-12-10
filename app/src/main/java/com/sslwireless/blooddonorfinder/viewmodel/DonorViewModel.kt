
package com.sslwireless.blooddonorfinder.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sslwireless.blooddonorfinder.models.DonorListResponse
import com.sslwireless.blooddonorfinder.models.BloodFinderResourcesResponse
import com.sslwireless.blooddonorfinder.models.FilterCriteria
import com.sslwireless.blooddonorfinder.network.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DonorViewModel : ViewModel() {

    // All Donors
    private val _donors =
        MutableStateFlow<List<DonorListResponse.Data.DonorData>>(emptyList())

    val donors: StateFlow<List<DonorListResponse.Data.DonorData>> = _donors

    // Loading State
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // Pagination State
    private val _hasMore = MutableStateFlow(true)
    val hasMore: StateFlow<Boolean> = _hasMore

    // Filtered Donors
    private val _filteredDonors =
        MutableStateFlow<List<DonorListResponse.Data.DonorData>>(emptyList())

    val filteredDonors: StateFlow<List<DonorListResponse.Data.DonorData>> =
        _filteredDonors

    private val _isFiltering = MutableStateFlow(false)
    val isFiltering: StateFlow<Boolean> = _isFiltering

    // API Error State
    private val _loadError = MutableStateFlow(false)
    val loadError: StateFlow<Boolean> = _loadError

    // Blood Finder Resources
    private val _resources =
        MutableStateFlow<BloodFinderResourcesResponse?>(null)

    val resources: StateFlow<BloodFinderResourcesResponse?> = _resources

    private var currentPage = 0
    private var lastPage = 1

    // Currently selected filters
    private var activeFilterCriteria: FilterCriteria? = null

    // Keep your actual existing Authorization value here
    private val authorization = "Bearer **Your Real API KEY**"

    init {
        loadNextPage()
        loadResources()
    }

    // Load Resources
    fun loadResources() {
        viewModelScope.launch {
            try {
                Log.d("RESOURCE_API", "Resources API request started")

                val response = RetrofitInstance.api.getBloodFinderResources(
                    authorization = authorization
                )

                _resources.value = response

                Log.d("RESOURCE_API", "API CODE: ${response.code}")
                Log.d(
                    "RESOURCE_API",
                    "COMPANIES: ${response.data?.companies?.size}"
                )

            } catch (e: Exception) {
                Log.e("RESOURCE_API", "API ERROR: ${e.message}", e)
            }
        }
    }

    // Load next API page for normal Donor List
    fun loadNextPage() {

        if (_isLoading.value || !_hasMore.value || _loadError.value) {
            return
        }

        viewModelScope.launch {
            _isLoading.value = true

            try {
                fetchPage(currentPage + 1)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Load all donors
    fun loadAllDonors() {

        if (_isLoading.value || !_hasMore.value) return

        viewModelScope.launch {
            _isLoading.value = true

            try {
                while (_hasMore.value) {
                    val success = fetchPage(currentPage + 1)

                    if (!success) break
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Apply selected filters using two parallel batches
    fun applyFilters(criteria: FilterCriteria) {

        activeFilterCriteria = criteria

        viewModelScope.launch {

            // Wait for existing page request to finish
            while (_isLoading.value) {
                delay(50)
            }

            _isFiltering.value = true
            _isLoading.value = true
            _loadError.value = false
            _filteredDonors.value = emptyList()

            try {

                // Make sure first page has loaded
                if (currentPage == 0) {

                    val success = fetchPage(1)

                    if (!success) {
                        return@launch
                    }
                }

                Log.d("DONOR_FILTER", "LAST PAGE: $lastPage")

                // First batch: Page 1 to Page 97
                val firstBatchEnd = minOf(97, lastPage)

                Log.d(
                    "DONOR_FILTER",
                    "FIRST BATCH: Pages 1 to $firstBatchEnd"
                )

                val firstBatchDonors = fetchPagesInParallel(
                    startPage = 1,
                    endPage = firstBatchEnd
                )

                Log.d(
                    "DONOR_FILTER",
                    "FIRST BATCH COMPLETED: ${firstBatchDonors.size} donors"
                )

                // Second batch: Page 98 to last page
                val secondBatchDonors =
                    if (lastPage >= 98) {

                        Log.d(
                            "DONOR_FILTER",
                            "SECOND BATCH: Pages 98 to $lastPage"
                        )

                        fetchPagesInParallel(
                            startPage = 98,
                            endPage = lastPage
                        )

                    } else {
                        emptyList()
                    }

                Log.d(
                    "DONOR_FILTER",
                    "SECOND BATCH COMPLETED: ${secondBatchDonors.size} donors"
                )

                // Combine donors from both batches
                val allDonors = firstBatchDonors + secondBatchDonors

                // Apply selected filters
                val matchingDonors = filterDonors(
                    donors = allDonors,
                    criteria = criteria
                )

                _filteredDonors.value = matchingDonors

                Log.d("DONOR_FILTER", "TOTAL DONORS: ${allDonors.size}")
                Log.d("DONOR_FILTER", "MATCHING DONORS: ${matchingDonors.size}")

            } catch (e: Exception) {

                _loadError.value = true

                Log.e(
                    "DONOR_FILTER",
                    "FILTER API ERROR: ${e.message}",
                    e
                )

            } finally {

                _isLoading.value = false
                _isFiltering.value = false
            }
        }
    }

    // Fetch multiple pages simultaneously
    private suspend fun fetchPagesInParallel(
        startPage: Int,
        endPage: Int
    ): List<DonorListResponse.Data.DonorData> {

        if (startPage > endPage) {
            return emptyList()
        }

        return coroutineScope {
            (startPage..endPage).map { page ->

                async {
                    Log.d(
                        "DONOR_FILTER",
                        "Parallel request started: Page $page"
                    )

                    val response = RetrofitInstance.api.getDonors(
                        page = page,
                        authorization = authorization
                    )

                    Log.d(
                        "DONOR_FILTER",
                        "Page $page completed"
                    )

                    response.data?.data ?: emptyList()
                }

            }.awaitAll().flatten()
        }
    }

    // Filter donor list
    private fun filterDonors(
        donors: List<DonorListResponse.Data.DonorData>,
        criteria: FilterCriteria
    ): List<DonorListResponse.Data.DonorData> {

        return donors.filter { donor ->

            // Multiple blood group matching (OR)
            val bloodGroupMatches =
                criteria.bloodGroups.isEmpty() ||
                        criteria.bloodGroups.any { group ->
                            donor.bloodGroup?.trim()?.equals(
                                group.trim(),
                                ignoreCase = true
                            ) == true
                        }

            // Multiple company matching (OR)
            val companyMatches =
                criteria.companies.isEmpty() ||
                        criteria.companies.any { company ->
                            donor.companyName?.trim()?.equals(
                                company.trim(),
                                ignoreCase = true
                            ) == true
                        }

            // Multiple department matching (OR)
            // Format: CompanyName|DepartmentName
            val departmentMatches =
                criteria.departments.isEmpty() ||
                        criteria.departments.any { department ->

                            val parts = department.split("|", limit = 2)

                            if (parts.size == 2) {

                                val selectedCompany = parts[0].trim()
                                val selectedDepartment = parts[1].trim()

                                donor.companyName?.trim()?.equals(
                                    selectedCompany,
                                    ignoreCase = true
                                ) == true &&
                                        donor.department?.trim()?.equals(
                                            selectedDepartment,
                                            ignoreCase = true
                                        ) == true

                            } else {

                                donor.department?.trim()?.equals(
                                    department.trim(),
                                    ignoreCase = true
                                ) == true
                            }
                        }

            // Single gender matching
            val genderMatches =
                criteria.gender.isBlank() ||
                        normalizeGender(donor.gender) ==
                        normalizeGender(criteria.gender)

            // Different filter categories use AND
            bloodGroupMatches &&
                    companyMatches &&
                    departmentMatches &&
                    genderMatches
        }
    }

    // Fetch a specific API page for normal pagination
    private suspend fun fetchPage(page: Int): Boolean {

        return try {

            Log.d("DONOR_API", "Loading Page: $page")

            val response = RetrofitInstance.api.getDonors(
                page = page,
                authorization = authorization
            )

            Log.d("DONOR_API", "API CODE: ${response.code}")

            val newDonors = response.data?.data ?: emptyList()

            _donors.value = _donors.value + newDonors

            currentPage = page
            lastPage = response.data?.lastPage ?: page

            _hasMore.value = currentPage < lastPage

            // Reapply active filters whenever a new page arrives
            activeFilterCriteria?.let { criteria ->

                _filteredDonors.value = filterDonors(
                    donors = _donors.value,
                    criteria = criteria
                )
            }

            _loadError.value = false

            Log.d("DONOR_API", "NEW DONORS: ${newDonors.size}")
            Log.d("DONOR_API", "TOTAL LOADED: ${_donors.value.size}")
            Log.d("DONOR_API", "LAST PAGE: $lastPage")

            true

        } catch (e: Exception) {

            _loadError.value = true

            Log.e("DONOR_API", "API ERROR: ${e.message}", e)

            false
        }
    }

    // Normalize API gender values
    private fun normalizeGender(gender: String?): String {

        return when (gender?.trim()?.uppercase()) {

            "M", "MALE" -> "Male"

            "F", "FEMALE" -> "Female"

            else -> ""
        }
    }
}

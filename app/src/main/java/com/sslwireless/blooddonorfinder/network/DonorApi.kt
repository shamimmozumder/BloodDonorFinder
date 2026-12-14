
package com.sslwireless.blooddonorfinder.network

import com.sslwireless.blooddonorfinder.models.DonorListResponse
import com.sslwireless.blooddonorfinder.models.BloodFinderResourcesResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface DonorApi {

    // Get donor list
    @GET("blood-finder")
    suspend fun getDonors(
        @Query("page") page: Int = 1
    ): DonorListResponse

    // Get blood finder resources (Companies & Departments)
    @GET("blood-finder-resources")
    suspend fun getBloodFinderResources(): BloodFinderResourcesResponse
}

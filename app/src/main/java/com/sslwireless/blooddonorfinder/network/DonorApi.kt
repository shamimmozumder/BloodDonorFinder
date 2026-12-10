
package com.sslwireless.blooddonorfinder.network

import com.sslwireless.blooddonorfinder.models.DonorListResponse
import com.sslwireless.blooddonorfinder.models.BloodFinderResourcesResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface DonorApi {

    //get donor list
    @GET("blood-finder")
    suspend fun getDonors(
        @Query("page") page: Int = 1,
        @Header("Authorization") authorization: String
    ): DonorListResponse

    //Get blood finder Resources(Companies & Departments)
    @GET("blood-finder-resources")
    suspend fun getBloodFinderResources(
        @Header("Authorization") authorization: String
    ): BloodFinderResourcesResponse


}

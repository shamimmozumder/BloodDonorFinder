package com.sslwireless.blooddonorfinder.models


import com.google.gson.annotations.SerializedName

data class DonorListResponse(
    @SerializedName("code") val code: Int?,
    @SerializedName("messages") val messages: List<Any?>?,
    @SerializedName("data") val `data`: Data?
) {
    data class Data(
        @SerializedName("current_page") val currentPage: Int?,
        @SerializedName("data") val `data`: List<DonorData>?,
        @SerializedName("first_page_url") val firstPageUrl: String?,
        @SerializedName("from") val from: Int?,
        @SerializedName("last_page") val lastPage: Int?,
        @SerializedName("last_page_url") val lastPageUrl: String?,
        @SerializedName("links") val links: List<Link?>?,
        @SerializedName("next_page_url") val nextPageUrl: String?,
        @SerializedName("path") val path: String?,
        @SerializedName("per_page") val perPage: Int?,
        @SerializedName("prev_page_url") val prevPageUrl: Any?,
        @SerializedName("to") val to: Int?,
        @SerializedName("total") val total: Int?
    ) {
        data class DonorData(
            @SerializedName("id") val id: Int?,
            @SerializedName("name") val name: String?,
            @SerializedName("company_name") val companyName: String?,
            @SerializedName("designation") val designation: String?,
            @SerializedName("emp_id") val empId: String?,
            @SerializedName("department") val department: String?,
            @SerializedName("date_of_birth") val dateOfBirth: String?,
            @SerializedName("age") val age: Int?,
            @SerializedName("gender") val gender: String?,
            @SerializedName("blood_group") val bloodGroup: String?,
            @SerializedName("cell_no") val cellNo: String?,
            @SerializedName("status") val status: Int?
        )

        data class Link(
            @SerializedName("url") val url: String?,
            @SerializedName("label") val label: String?,
            @SerializedName("page") val page: Int?,
            @SerializedName("active") val active: Boolean?
        )
    }
}
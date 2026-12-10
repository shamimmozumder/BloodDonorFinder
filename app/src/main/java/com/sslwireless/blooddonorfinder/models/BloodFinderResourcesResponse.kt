
package com.sslwireless.blooddonorfinder.models

import com.google.gson.annotations.SerializedName

data class BloodFinderResourcesResponse(
    @SerializedName("code") val code: Int?,
    @SerializedName("messages") val messages: List<Any?>?,
    @SerializedName("data") val `data`: Data?
) {
    data class Data(
        @SerializedName("blood_groups") val bloodGroups: List<BloodGroup>?,
        @SerializedName("companies") val companies: List<Company>?
    ) {
        data class BloodGroup(
            @SerializedName("blood_group") val bloodGroup: String?
        )

        data class Company(
            @SerializedName("company_name") val companyName: String?,
            @SerializedName("departments") val departments: List<Department>?
        )

        data class Department(
            @SerializedName("department_name") val departmentName: String?
        )
    }
}

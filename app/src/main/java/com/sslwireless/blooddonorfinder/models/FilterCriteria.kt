package com.sslwireless.blooddonorfinder.models

data class FilterCriteria(
    val bloodGroups: Set<String> = emptySet(),
    val companies: Set<String> = emptySet(),
    val departments: Set<String> = emptySet(),
    val gender: String = ""
)
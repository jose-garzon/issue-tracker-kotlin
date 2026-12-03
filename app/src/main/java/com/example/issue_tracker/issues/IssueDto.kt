package com.example.issue_tracker.issues

import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// Github data
data class IssueDto(
    val number: Int,
    val title: String,
    val body: String?,
    val state: String,
    @SerializedName("state_reason") val stateReason: String?,
    val labels: List<LabelDto>,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("pull_request") val pullRequest: Any?
)

data class LabelDto(
    val name: String
)

// Data sent to GitHub
data class IssueRequest(
    val title: String,
    val body: String?,
    val labels: List<String>,
    val state: String? = null,
    @SerializedName("state_reason") val stateReason: String? = null
)

// Github to IssueEntity
fun IssueDto.toEntity(): IssueEntity {
    return IssueEntity(
        githubNumber = number,
        title = title,
        description = body,
        priority = findPriority(labels),
        status = if (state == "closed") Status.CLOSED else Status.OPEN,
        creationDate = parseDate(createdAt),
        updatedAt = parseDate(updatedAt)
    )
}

private fun findPriority(labels: List<LabelDto>): Priority {
    for (label in labels) {
        when (label.name.lowercase()) {
            "high" -> return Priority.HIGH
            "medium" -> return Priority.MEDIUM
            "low" -> return Priority.LOW
        }
    }
    return Priority.NONE
}

private fun parseDate(date: String): Long {
    val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
    format.timeZone = TimeZone.getTimeZone("UTC")
    return format.parse(date)?.time ?: 0L
}

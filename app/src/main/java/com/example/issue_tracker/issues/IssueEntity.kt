package com.example.issue_tracker.issues
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "issues")
data class IssueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "github_number") val githubNumber: Int? = null,
    val title: String,
    val description: String?,
    val priority: Priority,
    val status: Status,
    @ColumnInfo(name = "creation_date") val creationDate: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)
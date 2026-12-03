package com.example.issue_tracker

import android.app.Application
import com.example.issue_tracker.db.AppDatabase
import com.example.issue_tracker.issues.IssuesRepository

class IssueTrackerApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val issuesRepository: IssuesRepository by lazy { IssuesRepository(database.issueDao()) }
}
package com.example.issue_tracker

import android.app.Application
import com.example.issue_tracker.db.AppDatabase
import com.example.issue_tracker.github.GitHubClient
import com.example.issue_tracker.issues.GitHubIssuesService
import com.example.issue_tracker.issues.IssuesRepository

class IssueTrackerApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }

    val issuesRepository: IssuesRepository by lazy {
        val api = GitHubClient.retrofit.create(GitHubIssuesService::class.java)
        IssuesRepository(database.issueDao(), api)
    }
}

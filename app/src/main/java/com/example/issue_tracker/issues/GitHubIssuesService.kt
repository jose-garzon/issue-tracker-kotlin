package com.example.issue_tracker.issues

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface GitHubIssuesService {

    @GET("repos/jose-garzon/issue-tracker-kotlin/issues?state=all")
    suspend fun getIssues(): List<IssueDto>

    @POST("repos/jose-garzon/issue-tracker-kotlin/issues")
    suspend fun createIssue(@Body request: IssueRequest): IssueDto

    @PATCH("repos/jose-garzon/issue-tracker-kotlin/issues/{number}")
    suspend fun updateIssue(@Path("number") number: Int, @Body request: IssueRequest): IssueDto
}

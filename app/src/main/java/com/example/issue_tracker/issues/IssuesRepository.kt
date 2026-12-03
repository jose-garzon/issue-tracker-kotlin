package com.example.issue_tracker.issues

import kotlinx.coroutines.flow.Flow

class IssuesRepository(
    private val dao: IssueDao,
    private val api: GitHubIssuesService
) {

    fun getAll(): Flow<List<IssueEntity>> {
        return dao.getAll()
    }

    suspend fun refresh() {
        val issues = api.getIssues()

        for (dto in issues) {
            if (dto.pullRequest != null) continue
            if (dto.stateReason == "not_planned") continue

            val existing = dao.getByGithubNumber(dto.number)
            if (existing == null) {
                dao.insert(dto.toEntity())
            } else {
                dao.update(dto.toEntity().copy(id = existing.id))
            }
        }
    }

    suspend fun create(title: String, description: String?, priority: Priority) {
        val request = IssueRequest(
            title = title,
            body = description,
            labels = priorityLabel(priority)
        )
        val created = api.createIssue(request)
        dao.insert(created.toEntity())
    }

    suspend fun changeStatus(issue: IssueEntity, status: Status) {
        val number = issue.githubNumber ?: return
        val request = IssueRequest(
            title = issue.title,
            body = issue.description,
            labels = priorityLabel(issue.priority),
            state = if (status == Status.CLOSED) "closed" else "open"
        )
        val updated = api.updateIssue(number, request)
        dao.update(updated.toEntity().copy(id = issue.id))
    }

    suspend fun delete(issue: IssueEntity) {
        val number = issue.githubNumber
        if (number != null) {
            val request = IssueRequest(
                title = issue.title,
                body = issue.description,
                labels = priorityLabel(issue.priority),
                state = "closed",
                stateReason = "not_planned"
            )
            api.updateIssue(number, request)
        }
        dao.delete(issue)
    }

    private fun priorityLabel(priority: Priority): List<String> {
        return if (priority == Priority.NONE) emptyList() else listOf(priority.name.lowercase())
    }
}

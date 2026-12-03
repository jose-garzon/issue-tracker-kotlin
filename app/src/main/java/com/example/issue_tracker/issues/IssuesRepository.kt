package com.example.issue_tracker.issues

import kotlinx.coroutines.flow.Flow

class IssuesRepository(private val dao: IssueDao) {
    // read

    fun getAll(): Flow<List<IssueEntity>> {
        return dao.getAll()
    }

    fun getById(id: Long): Flow<IssueEntity?> {
        return dao.getById(id)
    }

    fun getByStatus(status: Status): Flow<List<IssueEntity>> {
        return dao.getByStatus(status)
    }

    // write

    suspend fun create(
        title: String,
        description: String?,
        priority: Priority
    ): Long {
        val now = System.currentTimeMillis()
        val issue = IssueEntity(
            title = title,
            description = description,
            priority = priority,
            status = Status.OPEN,
            creationDate = now,
            updatedAt = now
        )
        return dao.insert(issue)
}

suspend fun update(issue: IssueEntity) {
    val now = System.currentTimeMillis()
    dao.update(issue.copy(updatedAt = now))
}

suspend fun changeStatus(issue: IssueEntity, status: Status) {
        update(issue.copy(status = status))
    }

    suspend fun delete(issue: IssueEntity) {
        dao.delete(issue)
    }
}
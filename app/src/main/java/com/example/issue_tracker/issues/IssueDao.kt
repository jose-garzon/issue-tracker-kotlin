package com.example.issue_tracker.issues
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow


@Dao
interface IssueDao {
    // read

    @Query("SELECT * FROM issues ORDER BY creation_date DESC")
    fun getAll(): Flow<List<IssueEntity>>

    @Query("SELECT * FROM issues WHERE id = :id")
    fun getById(id: Long): Flow<IssueEntity?>

    @Query("SELECT * FROM issues WHERE status = :status ORDER BY creation_date DESC")
    fun getByStatus(status: Status): Flow<List<IssueEntity>>

    // write

    @Insert
    suspend fun insert(issue: IssueEntity): Long

    @Update
    suspend fun update(issue: IssueEntity)

    @Delete
    suspend fun delete(issue: IssueEntity)

    // github sync

    @Query("SELECT * FROM issues WHERE github_number = :number")
    suspend fun getByGithubNumber(number: Int): IssueEntity?

    @Query("SELECT * FROM issues WHERE github_number IS NULL")
    suspend fun getPendingUpload(): List<IssueEntity>
}
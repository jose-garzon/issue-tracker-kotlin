package com.example.issue_tracker.issues
import com.example.issue_tracker.IssueTrackerApp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IssueListViewModel(
    private val repository: IssuesRepository
) : ViewModel() {

    val issues: StateFlow<List<IssueEntity>> = repository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun create(title: String, description: String, priority: Priority): Boolean {
        if (title.isBlank()) return false
        viewModelScope.launch {
            repository.create(
                title = title.trim(),
                description = description.trim().ifBlank { null },
                priority = priority
            )
        }
        return true
    }

    fun toggleStatus(issue: IssueEntity) {
        val newStatus = if (issue.status == Status.OPEN) Status.CLOSED else Status.OPEN
        viewModelScope.launch { repository.changeStatus(issue, newStatus) }
    }

    fun delete(issue: IssueEntity) {
        viewModelScope.launch { repository.delete(issue) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as IssueTrackerApp
                IssueListViewModel(app.issuesRepository)
            }
        }
    }
}
package com.example.issue_tracker.issues

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.issue_tracker.IssueTrackerApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IssueListViewModel(
    private val repository: IssuesRepository
) : ViewModel() {

    val issues: StateFlow<List<IssueEntity>> = repository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val error = MutableStateFlow<String?>(null)

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            try {
                repository.refresh()
            } catch (e: Exception) {
                error.value = "Could not sync: ${e.message}"
            }
        }
    }

    fun create(title: String, description: String, priority: Priority): Boolean {
        if (title.isBlank()) return false

        viewModelScope.launch {
            try {
                repository.create(title.trim(), description.trim().ifBlank { null }, priority)
            } catch (e: Exception) {
                error.value = "Could not create: ${e.message}"
            }
        }
        return true
    }

    fun toggleStatus(issue: IssueEntity) {
        val newStatus = if (issue.status == Status.OPEN) Status.CLOSED else Status.OPEN

        viewModelScope.launch {
            try {
                repository.changeStatus(issue, newStatus)
            } catch (e: Exception) {
                error.value = "Could not update: ${e.message}"
            }
        }
    }

    fun delete(issue: IssueEntity) {
        viewModelScope.launch {
            try {
                repository.delete(issue)
            } catch (e: Exception) {
                error.value = "Could not delete: ${e.message}"
            }
        }
    }

    fun errorShown() {
        error.value = null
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

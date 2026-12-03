package com.example.issue_tracker

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.issue_tracker.issues.IssueAdapter
import com.example.issue_tracker.issues.IssueEntity
import com.example.issue_tracker.issues.IssueListViewModel
import com.example.issue_tracker.issues.Priority
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: IssueListViewModel by viewModels { IssueListViewModel.Factory }

    private val priorities = listOf(Priority.HIGH, Priority.MEDIUM, Priority.LOW)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        applySystemBarInsets()

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etDescription = findViewById<EditText>(R.id.etDescription)
        val spPriority = findViewById<Spinner>(R.id.spPriority)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val btnSync = findViewById<Button>(R.id.btnSync)
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        val rvIssues = findViewById<RecyclerView>(R.id.rvIssues)

        spPriority.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            priorities.map { it.name }
        )
        spPriority.setSelection(1)

        val adapter = IssueAdapter(
            onClick = { issue -> viewModel.toggleStatus(issue) },
            onLongClick = { issue -> confirmDelete(issue) }
        )
        rvIssues.layoutManager = LinearLayoutManager(this)
        rvIssues.adapter = adapter

        btnSync.setOnClickListener { viewModel.refresh() }

        btnAdd.setOnClickListener {
            val created = viewModel.create(
                title = etTitle.text.toString(),
                description = etDescription.text.toString(),
                priority = priorities[spPriority.selectedItemPosition]
            )
            if (created) {
                etTitle.text.clear()
                etDescription.text.clear()
            } else {
                etTitle.error = "Title is required"
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.issues.collect { issues ->
                        adapter.submitList(issues)
                        tvEmpty.visibility = if (issues.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
                launch {
                    viewModel.error.collect { message ->
                        if (message != null) {
                            Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
                            viewModel.errorShown()
                        }
                    }
                }
            }
        }
    }

    private fun applySystemBarInsets() {
        val root = findViewById<View>(R.id.main)
        val left = root.paddingLeft
        val top = root.paddingTop
        val right = root.paddingRight
        val bottom = root.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(left + bars.left, top + bars.top, right + bars.right, bottom + bars.bottom)
            insets
        }
    }

    private fun confirmDelete(issue: IssueEntity) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Delete Issue")
            .setMessage("Delete \"${issue.title}\"?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ -> viewModel.delete(issue) }
            .show()
    }
}
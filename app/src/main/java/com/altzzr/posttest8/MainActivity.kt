package com.altzzr.posttest8

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.altzzr.posttest8.databinding.ActivityMainBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity(), TaskAdapter.OnAdapterListener {

    private lateinit var rvTasks: RecyclerView
    private lateinit var tasksRef: DatabaseReference
    private lateinit var binding: ActivityMainBinding
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        rvTasks = binding.rvTasks
        rvTasks.layoutManager = LinearLayoutManager(this)

        tasksRef = FirebaseDatabase.getInstance().getReference("tasks")

        setupRecyclerView()
        fetchData()
        setupAddButton()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(mutableListOf(), this)
        rvTasks.adapter = taskAdapter
    }

    private fun fetchData() {

        tasksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val tasks = mutableListOf<Task>()
                for (data in snapshot.children) {
                    val task = data.getValue(Task::class.java)
                    task?.let { tasks.add(it) }
                }
                if (tasks.isEmpty()) {
                    rvTasks.visibility = View.GONE
                    binding.emptyView.visibility = View.VISIBLE
                } else {
                    rvTasks.visibility = View.VISIBLE
                    binding.emptyView.visibility = View.GONE
                }
                taskAdapter.updateTasks(tasks)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAddTask.setOnClickListener {
            val dialog = AddTaskDialog(this, tasksRef)
            dialog.show()
        }
    }

    override fun onUpdate(task: Task) {
        val dialog = AddTaskDialog(this, tasksRef, task)
        dialog.show()
    }

    override fun onDelete(task: Task) {
        task.id?.let { tasksRef.child(it).removeValue() }
    }

    override fun onCheck(task: Task, isChecked: Boolean) {
        task.id?.let {
            tasksRef.child(it).child("completed").setValue(isChecked)
        }
    }
}

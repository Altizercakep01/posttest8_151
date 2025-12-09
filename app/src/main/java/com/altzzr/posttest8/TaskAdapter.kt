package com.altzzr.posttest8

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.altzzr.posttest8.databinding.ItemTaskBinding

class TaskAdapter(
    private var tasks: MutableList<Task>,
    private val listener: OnAdapterListener
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    interface OnAdapterListener {
        fun onUpdate(task: Task)
        fun onDelete(task: Task)
        fun onCheck(task: Task, isChecked: Boolean)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(tasks[position])
    }

    override fun getItemCount() = tasks.size

    inner class TaskViewHolder(private val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(task: Task) {
            binding.tvTitle.text = task.title
            binding.tvDescription.text = task.description
            binding.tvDueDate.text = task.dueDate
            binding.cbTaskCompleted.isChecked = task.isCompleted

            if (task.isCompleted) {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            binding.ivDelete.setOnClickListener { listener.onDelete(task) }
            binding.cbTaskCompleted.setOnCheckedChangeListener { _, isChecked ->
                listener.onCheck(task, isChecked)
            }
            itemView.setOnClickListener { listener.onUpdate(task) }
        }
    }

    fun updateTasks(newTasks: List<Task>) {
        tasks.clear()
        tasks.addAll(newTasks)
        notifyDataSetChanged()
    }
}
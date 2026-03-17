package com.example.todolist.view

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.databinding.ItemTaskBinding
import com.example.todolist.model.Task

class TaskAdapter(
    private var tasks: MutableList<Task>,
    private val onComplete: (Task) -> Unit,
    private val onEdit: (Task) -> Unit,
    private val onDelete: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val task = tasks[position]
        holder.binding.tvTaskName.text = task.name
        holder.binding.tvDeadline.text = if (task.deadline.isNotBlank()) "Дедлайн: ${task.deadline}" else "Без дедлайна"
        holder.binding.tvStatus.text = "Статус: ${task.status}"
        holder.binding.tvPriority.text = task.priority

        when (task.priority) {
            "Высокий" -> holder.binding.tvPriority.setTextColor(Color.RED)
            "Средний" -> holder.binding.tvPriority.setTextColor(Color.parseColor("#FF8C00"))
            "Низкий" -> holder.binding.tvPriority.setTextColor(Color.GREEN)
        }

        holder.binding.btnComplete.setOnClickListener { onComplete(task) }
        holder.binding.btnEdit.setOnClickListener { onEdit(task) }
        holder.binding.btnDelete.setOnClickListener { onDelete(task) }
    }

    override fun getItemCount() = tasks.size

    fun updateList(newList: List<Task>) {
        tasks.clear()
        tasks.addAll(newList)
        notifyDataSetChanged()
    }
}
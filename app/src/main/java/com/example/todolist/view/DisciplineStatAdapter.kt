package com.example.todolist.view

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.databinding.ItemDisciplineStatBinding
import com.example.todolist.viewmodel.StatisticsViewModel

class DisciplineStatAdapter(
    private var stats: MutableList<StatisticsViewModel.DisciplineStats>
) : RecyclerView.Adapter<DisciplineStatAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemDisciplineStatBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDisciplineStatBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val stat = stats[position]
        holder.binding.tvDisciplineName.text = stat.discipline.name
        holder.binding.tvCoefficient.text = "%.0f%%".format(stat.coefficient)
        holder.binding.tvTotal.text = "Всего: ${stat.total}"
        holder.binding.tvCompleted.text = "Выполнено: ${stat.completed}"
        holder.binding.tvOverdue.text = "Просрочено: ${stat.overdue}"
    }

    override fun getItemCount() = stats.size

    fun updateList(newList: List<StatisticsViewModel.DisciplineStats>) {
        stats.clear()
        stats.addAll(newList)
        notifyDataSetChanged()
    }
}
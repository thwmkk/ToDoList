package com.example.todolist.view

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.databinding.ItemDisciplineBinding
import com.example.todolist.model.Discipline

class DisciplineAdapter(
    private var disciplines: MutableList<Discipline>,
    private val onEdit: (Discipline) -> Unit,
    private val onDelete: (Discipline) -> Unit
) : RecyclerView.Adapter<DisciplineAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemDisciplineBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDisciplineBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val discipline = disciplines[position]
        holder.binding.tvDisciplineName.text = discipline.name
        holder.binding.btnEdit.setOnClickListener { onEdit(discipline) }
        holder.binding.btnDelete.setOnClickListener { onDelete(discipline) }
    }

    override fun getItemCount() = disciplines.size

    fun updateList(newList: List<Discipline>) {
        disciplines.clear()
        disciplines.addAll(newList)
        notifyDataSetChanged()
    }
}
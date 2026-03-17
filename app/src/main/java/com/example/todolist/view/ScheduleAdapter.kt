package com.example.todolist.view

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.databinding.ItemScheduleSlotBinding
import com.example.todolist.model.Discipline
import com.example.todolist.model.ScheduleSlot

class ScheduleAdapter(
    private var slots: MutableList<Pair<ScheduleSlot, Discipline>>,
    private val onDelete: (ScheduleSlot) -> Unit
) : RecyclerView.Adapter<ScheduleAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemScheduleSlotBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemScheduleSlotBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (slot, discipline) = slots[position]
        holder.binding.tvPairNumber.text = "${slot.pairNumber} пара"
        holder.binding.tvDisciplineName.text = discipline.name
        holder.binding.btnDeleteSlot.setOnClickListener { onDelete(slot) }
    }

    override fun getItemCount() = slots.size

    fun updateList(newList: List<Pair<ScheduleSlot, Discipline>>) {
        slots.clear()
        slots.addAll(newList)
        notifyDataSetChanged()
    }
}
package com.example.todolist.view

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.databinding.ItemFileBinding

class FileAdapter(
    private var files: MutableList<Uri>,
    private val onRemove: (Uri) -> Unit
) : RecyclerView.Adapter<FileAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemFileBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFileBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val uri = files[position]
        holder.binding.tvFileName.text = uri.lastPathSegment ?: "файл"
        holder.binding.btnRemoveFile.setOnClickListener { onRemove(uri) }
    }

    override fun getItemCount() = files.size

    fun updateList(newList: List<Uri>) {
        files.clear()
        files.addAll(newList)
        notifyDataSetChanged()
    }
}
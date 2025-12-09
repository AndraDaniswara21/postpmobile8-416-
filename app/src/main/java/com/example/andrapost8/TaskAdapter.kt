package com.example.andrapost8

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DatabaseReference

class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val tasksRef: DatabaseReference,
    private val onEdit: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkDone: CheckBox = itemView.findViewById(R.id.checkDone)
        val textTitle: TextView = itemView.findViewById(R.id.textTitleTask)
        val textDescription: TextView = itemView.findViewById(R.id.textDescriptionTask)
        val textDeadline: TextView = itemView.findViewById(R.id.textDeadlineTask)
        val buttonDelete: ImageView = itemView.findViewById(R.id.buttonDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun getItemCount(): Int = tasks.size

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.checkDone.setOnCheckedChangeListener(null)
        holder.checkDone.isChecked = task.isCompleted

        holder.textTitle.text = task.title
        holder.textDescription.text = task.description
        holder.textDeadline.text = task.deadline

        applyStrikethrough(holder.textTitle, task.isCompleted)
        applyStrikethrough(holder.textDescription, task.isCompleted)
        holder.itemView.alpha = if (task.isCompleted) 0.6f else 1.0f

        holder.checkDone.setOnCheckedChangeListener { _, isChecked ->
            task.isCompleted = isChecked

            task.id?.let { id ->
                tasksRef.child(id).child("completed").setValue(isChecked)
            }

            applyStrikethrough(holder.textTitle, isChecked)
            applyStrikethrough(holder.textDescription, isChecked)
            holder.itemView.alpha = if (isChecked) 0.6f else 1.0f

            holder.itemView.post {
                sortTasks()
            }
        }

        holder.buttonDelete.setOnClickListener {
            task.id?.let { id ->
                tasksRef.child(id).removeValue()
            }
        }

        holder.itemView.setOnClickListener {
            onEdit(task)
        }
    }

    fun setData(newList: List<Task>) {
        tasks.clear()
        tasks.addAll(newList)
        sortTasks()
    }

    fun sortTasks() {
        tasks.sortBy { it.isCompleted }
        notifyDataSetChanged()
    }

    private fun applyStrikethrough(textView: TextView, isCompleted: Boolean) {
        if (isCompleted) {
            textView.paintFlags = textView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            textView.setTextColor(0xFF999999.toInt())
        } else {
            textView.paintFlags = textView.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            textView.setTextColor(0xFF000000.toInt())
        }
    }
}

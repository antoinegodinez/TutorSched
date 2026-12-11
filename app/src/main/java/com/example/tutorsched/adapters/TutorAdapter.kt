package com.example.tutorsched.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.tutorsched.BookingActivity
import com.example.tutorsched.R
import com.example.tutorsched.models.Tutor

class TutorAdapter(
    private val context: Context,
    private val tutorList: List<Tutor>
) : RecyclerView.Adapter<TutorAdapter.TutorViewHolder>() {

    class TutorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvTutorName)
        val tvSubjects: TextView = itemView.findViewById(R.id.tvTutorSubjects)
        val btnBook: Button = itemView.findViewById(R.id.btnBookTutor)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TutorViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_tutor, parent, false)
        return TutorViewHolder(view)
    }

    override fun onBindViewHolder(holder: TutorViewHolder, position: Int) {
        val tutor = tutorList[position]
        holder.tvName.text = tutor.name

        // Show available schedule right below subjects when present
        holder.tvSubjects.text = if (tutor.availability.isNotBlank()) {
            "Subjects: ${tutor.subjects}\nAvailable: ${tutor.availability}"
        } else {
            "Subjects: ${tutor.subjects}"
        }

        holder.btnBook.setOnClickListener {
            val intent = Intent(context, BookingActivity::class.java).apply {
                putExtra("EXTRA_TUTOR_ID", tutor.id)
                putExtra("EXTRA_TUTOR_NAME", tutor.name)
                putExtra("EXTRA_TUTOR_SUBJECTS", tutor.subjects)
                putExtra("EXTRA_TUTOR_AVAILABILITY", tutor.availability)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = tutorList.size
}
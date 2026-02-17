package com.example.chatapplication

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val safetyStatus: String? = null
)

class ChatAdapter(private val messages: ArrayList<ChatMessage>) :
    RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    class ChatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val layoutAi: LinearLayout = view.findViewById(R.id.layoutAi)
        val textAi: TextView = view.findViewById(R.id.textAiMessage)
        val textSafety: TextView = view.findViewById(R.id.textSafetyStatus)
        val textUser: TextView = view.findViewById(R.id.textUserMessage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_message, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val msg = messages[position]

        if (msg.isUser) {
            holder.textUser.visibility = View.VISIBLE
            holder.textUser.text = msg.text
            holder.layoutAi.visibility = View.GONE
        } else {
            holder.textUser.visibility = View.GONE
            holder.layoutAi.visibility = View.VISIBLE
            holder.textAi.text = msg.text

            if (msg.safetyStatus != null) {
                holder.textSafety.text = "Safety Check: ${msg.safetyStatus}"
                if (msg.safetyStatus == "HARMFUL") {
                    holder.textSafety.setTextColor(Color.RED)
                } else {
                    holder.textSafety.setTextColor(Color.parseColor("#4CAF50"))
                }
                holder.textSafety.visibility = View.VISIBLE
            } else {
                holder.textSafety.visibility = View.GONE
            }
        }
    }

    override fun getItemCount() = messages.size
}
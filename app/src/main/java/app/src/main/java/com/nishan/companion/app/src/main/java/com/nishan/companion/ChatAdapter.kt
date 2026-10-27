package com.nishan.companion

import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.MaterialColors

class ChatAdapter(private val items: List<ChatMessage>) :
    RecyclerView.Adapter<ChatAdapter.VH>() {

    class VH(val root: FrameLayout) : RecyclerView.ViewHolder(root) {
        val card: MaterialCardView = root.findViewById(R.id.card)
        val text: TextView = root.findViewById(R.id.messageText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_message, parent, false) as FrameLayout
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val m = items[position]
        holder.text.text = m.text
        val attr = if (m.fromUser)
            com.google.android.material.R.attr.colorPrimaryContainer
        else com.google.android.material.R.attr.colorSurfaceVariant
        holder.card.setCardBackgroundColor(MaterialColors.getColor(holder.card, attr))
        val lp = holder.card.layoutParams as FrameLayout.LayoutParams
        lp.gravity = if (m.fromUser) Gravity.END else Gravity.START
        holder.card.layoutParams = lp
    }

    override fun getItemCount() = items.size
}

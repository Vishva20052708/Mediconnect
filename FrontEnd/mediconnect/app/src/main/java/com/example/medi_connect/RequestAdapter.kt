package com.example.medi_connect

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.medi_connect.models.ItemRequest

class RequestAdapter(val ItemRequest : List<ItemRequest>) : RecyclerView.Adapter <RequestAdapter.RequestViewHolder>() {




    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        return RequestViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_request,parent,false)
        )
    }

    override fun getItemCount() = ItemRequest.size

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        val item = ItemRequest[position]
        holder.hospitalNameText.text = item.hospitalName
        holder.requestedTypeText.text = "Needed: ${item.requestedType} (${item.quantity} unit)"
        holder.urgencyText.text = "Urgency: ${item.urgency}"
        holder.addressText.text = item.fullAddress
        holder.distanceText.text = "${item.distanceKm} km away"

        holder.acceptButton.setOnClickListener {
            // Implement action for accepting the request
        }

    }



    class RequestViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val hospitalNameText: TextView = view.findViewById(R.id.hospitalNameText)
        val requestedTypeText: TextView = view.findViewById(R.id.requestedTypeText)
        val urgencyText: TextView = view.findViewById(R.id.urgencyText)
        val addressText: TextView = view.findViewById(R.id.addressText)
        val distanceText: TextView = view.findViewById(R.id.distanceText)
        val acceptButton: Button = view.findViewById(R.id.acceptButton)
    }

}
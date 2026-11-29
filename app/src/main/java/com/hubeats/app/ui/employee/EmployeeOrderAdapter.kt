package com.hubeats.app.ui.employee

import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.hubeats.app.data.entity.Order
import com.hubeats.app.databinding.ItemEmployeeOrderBinding
import com.hubeats.app.util.StatusColors   // ADDED: shared status colours (same as student side)

class EmployeeOrderAdapter(
    private val onOrderClick: (Order) -> Unit
) : ListAdapter<Order, EmployeeOrderAdapter.EmployeeViewHolder>(DiffCallback) {
    companion object {

        private val DiffCallback = object : DiffUtil.ItemCallback<Order>() {

            override fun areItemsTheSame(oldItem: Order, newItem: Order): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Order, newItem: Order): Boolean {
                return oldItem == newItem
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmployeeViewHolder {
        val binding = ItemEmployeeOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EmployeeViewHolder(binding, onOrderClick)
    }

    override fun onBindViewHolder(holder: EmployeeViewHolder, position: Int) {
        holder.bind(currentList[position])
    }

    override fun getItemCount(): Int = currentList.size

    class EmployeeViewHolder(
        private val binding: ItemEmployeeOrderBinding,
        private val onOrderClick: (Order) -> Unit) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(order: Order) {
            binding.studentName.text = order.studentName.trim()
            binding.orderId.text = order.id.toString().trim()
            binding.itemsSummary.text = order.itemsSummary.trim()
            binding.orderTotal.text = order.total.toString().trim()
            binding.orderStatus.text = order.status.trim()

            // ADDED: badge background by status (blue / orange / green / grey), same colours as the student chips
            binding.orderStatus.setBackgroundResource(StatusColors.forStatus(order.status.trim()))

            binding.root.setOnClickListener { onOrderClick(order) }
        }
    }

}

package com.hubeats.app.ui.employee

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import com.hubeats.app.data.entity.Order
import com.hubeats.app.data.entity.OrderStatus
import com.hubeats.app.databinding.FragmentEmployeeOrderDetailBinding
import com.hubeats.app.viewmodel.EmployeeOrdersViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EmployeeOrderDetailFragment : Fragment() {

    private var _binding: FragmentEmployeeOrderDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EmployeeOrdersViewModel by viewModels {
        ViewModelProvider.AndroidViewModelFactory
            .getInstance(requireActivity().application)
    }

    private var currentOrder: Order? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEmployeeOrderDetailBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val orderId =
            EmployeeOrderDetailFragmentArgs.fromBundle(requireArguments()).orderId

        viewModel.getOrder(orderId).observe(viewLifecycleOwner) { order ->

            currentOrder = order

            if (order != null) {
                binding.detailStudentName.text = order.studentName
                binding.detailStatus.text = order.status
                binding.detailTotal.text = "Total: AED ${order.total}"

                // Display the time for each order status
                binding.detailPlacedTime.text =
                    formatTimestamp(order.placedAt)

                binding.detailInProgressTime.text =
                    formatTimestamp(order.inProgressAt)

                binding.detailReadyTime.text =
                    formatTimestamp(order.readyAt)

                binding.detailPickedUpTime.text =
                    formatTimestamp(order.pickedUpAt)

                updateStatusButton(order.status)
            }
        }
        viewModel.getOrderItems(orderId).observe(viewLifecycleOwner) { items ->

            binding.detailOrdersList.text = items.joinToString("\n") { item ->
                "${item.itemName} x${item.quantity} - ${item.price * item.quantity}"
            }
        }

        binding.statusButton.setOnClickListener {
            val order = currentOrder ?: return@setOnClickListener

            val nextStatus = when (order.status) {
                OrderStatus.PLACED -> OrderStatus.IN_PROGRESS
                OrderStatus.IN_PROGRESS -> OrderStatus.READY
                OrderStatus.READY -> OrderStatus.PICKED_UP
                else -> null
            }

            if (nextStatus != null) {
                viewModel.updateOrderStatus(order, nextStatus)
            }
        }
    }

    private fun formatTimestamp(timestamp: Long?): String {
        return if (timestamp != null && timestamp > 0L) {
            val formatter = SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                Locale.getDefault()
            )
            formatter.format(Date(timestamp))
        } else {
            "Not yet available"
        }
    }

    private fun updateStatusButton(status: String) {
        binding.statusButton.text = when (status) {
            OrderStatus.PLACED -> "Start Preparing"
            OrderStatus.IN_PROGRESS -> "Mark as Ready"
            OrderStatus.READY -> "Mark as Picked Up"
            OrderStatus.PICKED_UP -> "Completed"
            else -> "Update Status"
        }

        binding.statusButton.isEnabled =
            status != OrderStatus.PICKED_UP
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

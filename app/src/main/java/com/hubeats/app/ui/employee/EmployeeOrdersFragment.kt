package com.hubeats.app.ui.employee

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.hubeats.app.databinding.FragmentEmployeeOrdersBinding
import com.hubeats.app.viewmodel.EmployeeOrdersViewModel
import com.hubeats.app.viewmodel.ViewModelFactory

class EmployeeOrdersFragment : Fragment() {

    private var _binding: FragmentEmployeeOrdersBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EmployeeOrdersViewModel by activityViewModels {
        ViewModelFactory(requireActivity().application)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEmployeeOrdersBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val selectedStatus =
            EmployeeOrdersFragmentArgs.fromBundle(requireArguments()).status

        val orderAdapter = EmployeeOrderAdapter { order ->
            val action =
                EmployeeOrdersFragmentDirections
                    .actionEmployeeOrdersToEmployeeOrderDetail(order.id)

            findNavController().navigate(action)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = orderAdapter
        }

        viewModel.ordersLive.observe(viewLifecycleOwner) { orders ->

            val filteredOrders = orders.filter { order ->
                // CHANGED : added "selectedStatus == null ||"
                // No status (opened from the drawer "Orders") = show ALL orders.
                // A status (opened from a dashboard card) = only that status, same as before.
                selectedStatus == null || order.status.equals(selectedStatus, ignoreCase = true)
            }

            orderAdapter.submitList(filteredOrders)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
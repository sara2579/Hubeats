package com.hubeats.app.ui.employee

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.hubeats.app.data.entity.OrderStatus
import com.hubeats.app.databinding.FragmentDashboardBinding
import com.hubeats.app.viewmodel.EmployeeOrdersViewModel

class DashboardFragment : Fragment() {

    private val viewModel: EmployeeOrdersViewModel by viewModels {
        ViewModelProvider.AndroidViewModelFactory
            .getInstance(requireActivity().application)
    }

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root

    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val statusPlacedObserver = Observer<Int> {
                newValue -> binding.placedCount.text = newValue.toString()
        }
        viewModel.statusPlaced.observe(viewLifecycleOwner, statusPlacedObserver)

        val statusInProgressObserver = Observer<Int> {
                newValue -> binding.inProgressCount.text = newValue.toString()
        }
        viewModel.statusInProgress.observe(viewLifecycleOwner, statusInProgressObserver)

        val statusReadyObserver = Observer<Int> {
                newValue -> binding.readyCount.text = newValue.toString()
        }
        viewModel.statusReady.observe(viewLifecycleOwner, statusReadyObserver)

        val statusPickedUpObserver = Observer<Int> {
                newValue -> binding.pickedUpCount.text = newValue.toString()
        }
        viewModel.statusPickedUp.observe(viewLifecycleOwner, statusPickedUpObserver)

        binding.dashboardPlaced.setOnClickListener {
            openOrders(OrderStatus.PLACED)
        }

        binding.dashboardInProgress.setOnClickListener {
            openOrders(OrderStatus.IN_PROGRESS)
        }

        binding.dashboardReady.setOnClickListener {
            openOrders(OrderStatus.READY)
        }

        binding.dashboardPickedUp.setOnClickListener {
            openOrders(OrderStatus.PICKED_UP)
        }
    }

    private fun openOrders(status: String) {
        val action =
            DashboardFragmentDirections
                .actionFragmentDashboardToEmployeeOrders(status)

        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}
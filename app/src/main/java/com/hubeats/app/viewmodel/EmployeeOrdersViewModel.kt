
package com.hubeats.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.hubeats.app.data.database.AppDatabase
import com.hubeats.app.data.entity.Order
import com.hubeats.app.data.entity.OrderItem
import com.hubeats.app.data.entity.OrderStatus
import com.hubeats.app.data.repository.HubEatsRepository
import com.hubeats.app.util.SessionManager
import kotlinx.coroutines.launch

class EmployeeOrdersViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application)

    // Restaurant belonging to the currently saved employee session
    val restaurantId: Int? = sessionManager.getRestaurantId()

    private val database = AppDatabase.getDatabase(application)
    private val repository = HubEatsRepository(database)

    // All orders for this employee's restaurant
    val ordersLive: LiveData<List<Order>> =
        restaurantId?.let {
            repository.getOrdersForRestaurant(it)
        } ?: MutableLiveData(emptyList())

    // Dashboard counts for this employee's restaurant
    val statusPlaced: LiveData<Int> =
        countByStatus(OrderStatus.PLACED)

    val statusInProgress: LiveData<Int> =
        countByStatus(OrderStatus.IN_PROGRESS)

    val statusReady: LiveData<Int> =
        countByStatus(OrderStatus.READY)

    val statusPickedUp: LiveData<Int> =
        countByStatus(OrderStatus.PICKED_UP)

    private fun countByStatus(status: String): LiveData<Int> {
        return restaurantId?.let {
            repository.countOrdersByStatus(it, status)
        } ?: MutableLiveData(0)
    }

    // Load one order using its ID
    fun getOrder(orderId: Int): LiveData<Order?> {
        return repository.getOrder(orderId)
    }

    // Load items belonging to one order
    fun getOrderItems(orderId: Int): LiveData<List<OrderItem>> {
        return repository.getOrderItems(orderId)
    }

    // Update an order's status
    fun updateOrderStatus(order: Order, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(order, newStatus)
        }
    }
}

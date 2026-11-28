
package com.hubeats.app.ui.employee

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.hubeats.app.R
import com.hubeats.app.data.database.AppDatabase
import com.hubeats.app.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EmployeeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)

        // TEMPORARY TEST EMPLOYEE SESSION
        sessionManager.saveUser(
            id = 3,
            fullName = "Hardee's Staff",
            role = "employee",
            restaurantId = 1
        )

        // Check that the test session was saved
        if (sessionManager.getRestaurantId() == null) {
            Toast.makeText(
                this,
                "Test session failed",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        val restaurantId = sessionManager.getRestaurantId()

        setContentView(R.layout.activity_employee)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(
            R.id.toolbar_employee
        )

        val restaurantDao = AppDatabase
            .getDatabase(applicationContext)
            .restaurantDao()

        restaurantDao.getAll().observe(this) { restaurants ->

            val restaurant = restaurants.find {
                it.id == restaurantId
            }

            toolbar.title = if (restaurant != null) {
                "Hubeats @ ${restaurant.name}"
            } else {
                "Hubeats @ Restaurant"
            }
        }
    }
}

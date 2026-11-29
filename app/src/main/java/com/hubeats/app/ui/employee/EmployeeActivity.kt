
package com.hubeats.app.ui.employee

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.navigation.NavigationView
import com.hubeats.app.R
import com.hubeats.app.data.database.AppDatabase
import com.hubeats.app.ui.about.AboutActivity
import com.hubeats.app.ui.auth.LoginActivity
import com.hubeats.app.util.SessionManager
import com.hubeats.app.util.ThemeHelper

class EmployeeActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applySavedTheme(this)
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)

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

        // TEMPORARY TEST EMPLOYEE SESSION
        val restaurantId = sessionManager.getRestaurantId()

        setContentView(R.layout.activity_employee)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(
            R.id.toolbar_employee
        )
        setSupportActionBar(toolbar)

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

        drawerLayout = findViewById(R.id.drawer_layout_employee)
        val navView = findViewById<NavigationView>(R.id.nav_view)

        appBarConfiguration = AppBarConfiguration(
            setOf(R.id.fragment_dashboard),
            drawerLayout
        )

        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)

        navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.Dark_Mode -> toggleDarkMode()
                R.id.About -> openAbout()
                R.id.Logout -> logOut()
                R.id.Dashboard -> navController.popBackStack(R.id.fragment_dashboard, false)
                // R.id.ManageMenu -> ....
                else -> NavigationUI.onNavDestinationSelected(item, navController)
            }
            drawerLayout.closeDrawers()
            true
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(appBarConfiguration)
    }

    private fun toggleDarkMode() {
        ThemeHelper.toggle(this)
    }

    private fun openAbout() {
        startActivity(Intent(this, AboutActivity::class.java))
    }

    private fun logOut() {
        SessionManager(this).logout()

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

}
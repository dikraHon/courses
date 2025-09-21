package com.example.courses

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.courses.di.CoursesApp
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private var bottomNavView: BottomNavigationView? = null
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        (application as CoursesApp).appComponent.inject(activity = this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment_activity_main) as NavHostFragment
        navController = navHostFragment.navController

        bottomNavView = findViewById(R.id.bottom_nav_view)
        bottomNavView?.setupWithNavController(navController)

        setupWindowsInsets()
        setupBottomNavVisibility()
    }

    private fun setupWindowsInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(
            /* view = */ findViewById(/* id = */ R.id.main)
        ) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(insets.left, insets.top, insets.right, 0)
            bottomNavView?.setPadding(0,0,0, insets.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun setupBottomNavVisibility() {
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.loginFragment -> {
                    bottomNavView?.visibility = View.GONE
                }
                else -> {
                    bottomNavView?.visibility = View.VISIBLE
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }

}
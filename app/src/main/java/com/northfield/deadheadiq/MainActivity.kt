package com.northfield.deadheadiq

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.deadheadiq.ui.DeadheadAppRoot
import com.northfield.deadheadiq.ui.DeadheadViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: DeadheadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntent(intent)
        setContent {
            DeadheadAppRoot(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val destination = intent?.getStringExtra(EXTRA_DESTINATION)
        val openFuel = intent?.getBooleanExtra(EXTRA_OPEN_FUEL_DIALOG, false) ?: false
        if (destination != null || openFuel) {
            viewModel.handleDeepLink(destination, openFuel)
        }
    }

    companion object {
        const val EXTRA_DESTINATION = "extra_destination"
        const val EXTRA_OPEN_FUEL_DIALOG = "extra_open_fuel_dialog"
    }
}

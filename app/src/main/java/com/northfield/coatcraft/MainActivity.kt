package com.northfield.coatcraft

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.coatcraft.ui.CoatCraftApp
import com.northfield.coatcraft.ui.CoatCraftViewModel
import com.northfield.coatcraft.ui.WorkbenchMode

class MainActivity : ComponentActivity() {
    private val viewModel: CoatCraftViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            handleShortcutIntent(intent)
        }
        setContent {
            CoatCraftApp(viewModel = viewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onActivityResumed()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShortcutIntent(intent)
    }

    private fun handleShortcutIntent(intent: Intent?) {
        when (intent?.action) {
            ACTION_STORE_LOOKUP -> viewModel.openStoreLookupShortcut()
            ACTION_NEW_RECIPE -> viewModel.setMode(WorkbenchMode.RECIPES)
        }
    }

    companion object {
        const val ACTION_STORE_LOOKUP = "com.northfield.coatcraft.ACTION_STORE_LOOKUP"
        const val ACTION_NEW_RECIPE = "com.northfield.coatcraft.ACTION_NEW_RECIPE"
    }
}

package com.example.funprime_antitheftapplication_tabiburrehman.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch



import androidx.activity.viewModels // <--- Requires androidx.activity:activity-ktx dependency
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.funprime_antitheftapplication_tabiburrehman.R
import com.example.funprime_antitheftapplication_tabiburrehman.databinding.ActivityMainBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private var pendingSwitchAction: (() -> Unit)? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) pendingSwitchAction?.invoke() else {
            resetSwitches()
            Toast.makeText(this, getString(R.string.toast_permission_denied), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.switchPocket.setOnClickListener {
            if (binding.switchPocket.isChecked) checkPermissionAndExecute { viewModel.togglePocket(true) }
            else viewModel.togglePocket(false)
        }
        binding.switchCharger.setOnClickListener {
            if (binding.switchCharger.isChecked) checkPermissionAndExecute { viewModel.toggleCharger(true) }
            else viewModel.toggleCharger(false)
        }
        binding.switchMotion.setOnClickListener {
            if (binding.switchMotion.isChecked) checkPermissionAndExecute { viewModel.toggleMotion(true) }
            else viewModel.toggleMotion(false)
        }
    }

    private fun checkPermissionAndExecute(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED -> action()
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    showRationaleDialog()
                    resetSwitches()
                }
                else -> {
                    pendingSwitchAction = action
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            action()
        }
    }

    private fun showRationaleDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.perm_title))
            .setMessage(getString(R.string.perm_rationale))
            .setPositiveButton(R.string.btn_grant) { _, _ ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            .setNegativeButton(R.string.btn_cancel) { _, _ -> resetSwitches() }
            .show()
    }

    private fun resetSwitches() {
        lifecycleScope.launch {
            binding.switchPocket.isChecked = viewModel.isPocketEnabled.value
            binding.switchCharger.isChecked = viewModel.isChargerEnabled.value
            binding.switchMotion.isChecked = viewModel.isMotionEnabled.value
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.isPocketEnabled.collectLatest { binding.switchPocket.isChecked = it } }
                launch { viewModel.isChargerEnabled.collectLatest { binding.switchCharger.isChecked = it } }
                launch { viewModel.isMotionEnabled.collectLatest { binding.switchMotion.isChecked = it } }
            }
        }
    }
}
package com.example.funprime_antitheftapplication_tabiburrehman.ui


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.funprime_antitheftapplication_tabiburrehman.data.DataStoreManager
import com.example.funprime_antitheftapplication_tabiburrehman.service.ChargerService
import com.example.funprime_antitheftapplication_tabiburrehman.service.MotionService
import com.example.funprime_antitheftapplication_tabiburrehman.service.PocketService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    application: Application,
    private val dataStore: DataStoreManager
) : AndroidViewModel(application) {

    private val context = application.applicationContext

    // Expose flows for UI Switches
    val isPocketEnabled = dataStore.isPocketEnabled
        .stateIn(viewModelScope, SharingStarted.Lazily, false)

    val isChargerEnabled = dataStore.isChargerEnabled
        .stateIn(viewModelScope, SharingStarted.Lazily, false)

    val isMotionEnabled = dataStore.isMotionEnabled
        .stateIn(viewModelScope, SharingStarted.Lazily, false)

    fun togglePocket(enable: Boolean) {
        viewModelScope.launch { dataStore.setPocketEnabled(enable) }
        if (enable) PocketService.start(context) else PocketService.stop(context)
    }

    fun toggleCharger(enable: Boolean) {
        viewModelScope.launch { dataStore.setChargerEnabled(enable) }
        if (enable) ChargerService.start(context) else ChargerService.stop(context)
    }

    fun toggleMotion(enable: Boolean) {
        viewModelScope.launch { dataStore.setMotionEnabled(enable) }
        if (enable) MotionService.start(context) else MotionService.stop(context)
    }

    // ... toggleMotion similarly
}
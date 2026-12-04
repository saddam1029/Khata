package com.example.khata.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khata.domain.model.DashboardSummary
import com.example.khata.domain.usecase.dashboard.ObserveDashboardUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    observeDashboard: ObserveDashboardUseCase
) : ViewModel() {

    val dashboard: StateFlow<DashboardSummary> = observeDashboard()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DashboardSummary()
        )
}

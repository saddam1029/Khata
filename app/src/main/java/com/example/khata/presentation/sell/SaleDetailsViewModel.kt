package com.example.khata.presentation.sell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khata.domain.model.Sale
import com.example.khata.domain.repository.SaleRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SaleDetailsViewModel(
    private val saleRepository: SaleRepository
) : ViewModel() {

    private val _sale = MutableStateFlow<Sale?>(null)
    val sale: StateFlow<Sale?> = _sale.asStateFlow()

    private var observeJob: Job? = null

    fun load(id: Long) {
        observeJob?.cancel()
        if (id <= 0L) {
            _sale.value = null
            return
        }
        observeJob = viewModelScope.launch {
            saleRepository.observeSale(id).collect { _sale.value = it }
        }
    }
}

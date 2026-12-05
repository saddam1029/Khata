package com.example.khata.ui.sell

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.khata.R
import com.example.khata.presentation.common.khataFactory
import com.example.khata.presentation.sell.SaleFormEvent
import com.example.khata.presentation.sell.SaleFormViewModel
import com.example.khata.util.MoneyFormat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class SaleFormActivity : AppCompatActivity() {

    private val viewModel: SaleFormViewModel by viewModels { khataFactory() }

    private lateinit var tilCustomer: TextInputLayout
    private lateinit var tilItems: TextInputLayout
    private lateinit var tilCost: TextInputLayout
    private lateinit var tilSelling: TextInputLayout
    private lateinit var tilReceived: TextInputLayout
    private lateinit var etCustomer: TextInputEditText
    private lateinit var etItems: TextInputEditText
    private lateinit var etCost: TextInputEditText
    private lateinit var etSelling: TextInputEditText
    private lateinit var etReceived: TextInputEditText
    private lateinit var tvRemaining: TextView
    private lateinit var tvProfit: TextView
    private lateinit var btnSave: MaterialButton

    private var suppressWatchers = false
    private var didPrefill = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_sale_form)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.sale_form_root)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.updatePadding(
                top = bars.top,
                bottom = maxOf(bars.bottom, ime.bottom)
            )
            insets
        }

        bindViews()
        val saleId = intent.getLongExtra(EXTRA_SALE_ID, -1L)
        if (saleId > 0) {
            findViewById<TextView>(R.id.tv_sale_form_title).setText(R.string.edit_sale)
        }
        viewModel.load(saleId)

        etCustomer.addTextChangedListener(SimpleWatcher {
            if (!suppressWatchers) viewModel.onCustomerChanged(it)
        })
        etItems.addTextChangedListener(SimpleWatcher {
            if (!suppressWatchers) viewModel.onItemsChanged(it)
        })
        etCost.addTextChangedListener(SimpleWatcher {
            if (!suppressWatchers) viewModel.onCostChanged(it)
        })
        etSelling.addTextChangedListener(SimpleWatcher {
            if (!suppressWatchers) viewModel.onSellingChanged(it)
        })
        etReceived.addTextChangedListener(SimpleWatcher {
            if (!suppressWatchers) viewModel.onReceivedChanged(it)
        })

        findViewById<ImageButton>(R.id.btn_sale_form_back).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.btn_cancel_sale).setOnClickListener { finish() }
        btnSave.setOnClickListener { viewModel.save() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        btnSave.isEnabled = !state.isSaving
                        tvRemaining.text = MoneyFormat.rs(state.remaining)
                        tvProfit.text = MoneyFormat.rs(state.profit)
                        tilCustomer.error = state.customerError
                        tilItems.error = state.itemsError
                        tilCost.error = state.costError
                        tilSelling.error = state.sellingError
                        tilReceived.error = state.receivedError

                        if (state.isLoaded && !didPrefill) {
                            didPrefill = true
                            suppressWatchers = true
                            etCustomer.setText(state.customerName)
                            etItems.setText(state.itemsDescription)
                            etCost.setText(state.totalCost)
                            etSelling.setText(state.sellingPrice)
                            etReceived.setText(state.receivedAmount)
                            suppressWatchers = false
                        }
                    }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            SaleFormEvent.Saved -> {
                                Toast.makeText(
                                    this@SaleFormActivity,
                                    R.string.sale_saved,
                                    Toast.LENGTH_SHORT
                                ).show()
                                finish()
                            }
                            is SaleFormEvent.Error -> {
                                Toast.makeText(
                                    this@SaleFormActivity,
                                    event.message,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun bindViews() {
        tilCustomer = findViewById(R.id.til_customer_name)
        tilItems = findViewById(R.id.til_items_description)
        tilCost = findViewById(R.id.til_total_cost)
        tilSelling = findViewById(R.id.til_selling_price)
        tilReceived = findViewById(R.id.til_received_amount)
        etCustomer = findViewById(R.id.et_customer_name)
        etItems = findViewById(R.id.et_items_description)
        etCost = findViewById(R.id.et_total_cost)
        etSelling = findViewById(R.id.et_selling_price)
        etReceived = findViewById(R.id.et_received_amount)
        tvRemaining = findViewById(R.id.tv_calculated_remaining)
        tvProfit = findViewById(R.id.tv_calculated_profit)
        btnSave = findViewById(R.id.btn_save_sale)
    }

    private class SimpleWatcher(private val onChange: (String) -> Unit) : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
        override fun afterTextChanged(s: Editable?) = onChange(s?.toString().orEmpty())
    }

    companion object {
        private const val EXTRA_SALE_ID = "extra_sale_id"

        fun createIntent(context: Context, saleId: Long = -1L): Intent {
            return Intent(context, SaleFormActivity::class.java).putExtra(EXTRA_SALE_ID, saleId)
        }
    }
}

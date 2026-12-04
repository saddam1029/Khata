package com.example.khata.ui.sell

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.khata.R
import com.example.khata.data.KhataRepository
import com.example.khata.data.Sale
import com.example.khata.util.MoneyFormat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class SaleFormActivity : AppCompatActivity() {

    private var editingSaleId: Long = -1L
    private var originalDateMillis: Long = System.currentTimeMillis()
    private var originalMarkedDone: Boolean = false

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_sale_form)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.sale_form_root)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = bars.top, bottom = bars.bottom)
            insets
        }

        bindViews()
        editingSaleId = intent.getLongExtra(EXTRA_SALE_ID, -1L)
        if (editingSaleId > 0) {
            findViewById<TextView>(R.id.tv_sale_form_title).setText(R.string.edit_sale)
            preload(editingSaleId)
        }

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = updateCalculations()
        }
        etCost.addTextChangedListener(watcher)
        etSelling.addTextChangedListener(watcher)
        etReceived.addTextChangedListener(watcher)
        updateCalculations()

        findViewById<ImageButton>(R.id.btn_sale_form_back).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.btn_cancel_sale).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.btn_save_sale).setOnClickListener { saveSale() }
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
    }

    private fun preload(id: Long) {
        val sale = KhataRepository.getSale(id) ?: return
        originalDateMillis = sale.dateMillis
        originalMarkedDone = sale.markedAsDone
        etCustomer.setText(sale.customerName)
        etItems.setText(sale.itemsDescription)
        etCost.setText(sale.totalCost.toLong().toString())
        etSelling.setText(sale.sellingPrice.toLong().toString())
        etReceived.setText(sale.receivedAmount.toLong().toString())
    }

    private fun updateCalculations() {
        val cost = MoneyFormat.parse(etCost.text?.toString().orEmpty())
        val selling = MoneyFormat.parse(etSelling.text?.toString().orEmpty())
        val received = MoneyFormat.parse(etReceived.text?.toString().orEmpty())
        tvRemaining.text = MoneyFormat.rs((selling - received).coerceAtLeast(0.0))
        tvProfit.text = MoneyFormat.rs(selling - cost)
    }

    private fun saveSale() {
        clearErrors()
        val customer = etCustomer.text?.toString()?.trim().orEmpty()
        val items = etItems.text?.toString()?.trim().orEmpty()
        val cost = MoneyFormat.parse(etCost.text?.toString().orEmpty())
        val selling = MoneyFormat.parse(etSelling.text?.toString().orEmpty())
        val received = MoneyFormat.parse(etReceived.text?.toString().orEmpty())

        var valid = true
        if (customer.isBlank()) {
            tilCustomer.error = getString(R.string.error_required)
            valid = false
        }
        if (items.isBlank()) {
            tilItems.error = getString(R.string.error_required)
            valid = false
        }
        if (etCost.text.isNullOrBlank()) {
            tilCost.error = getString(R.string.error_invalid_amount)
            valid = false
        }
        if (etSelling.text.isNullOrBlank() || selling <= 0) {
            tilSelling.error = getString(R.string.error_invalid_amount)
            valid = false
        }
        if (etReceived.text.isNullOrBlank()) {
            tilReceived.error = getString(R.string.error_invalid_amount)
            valid = false
        } else if (received > selling) {
            tilReceived.error = getString(R.string.error_received_exceeds)
            valid = false
        }
        if (!valid) return

        val id = if (editingSaleId > 0) editingSaleId else KhataRepository.nextId()
        val remaining = (selling - received).coerceAtLeast(0.0)
        val sale = Sale(
            id = id,
            customerName = customer,
            itemsDescription = items,
            totalCost = cost,
            sellingPrice = selling,
            receivedAmount = received,
            dateMillis = if (editingSaleId > 0) originalDateMillis else System.currentTimeMillis(),
            markedAsDone = if (remaining <= 0.0) {
                if (editingSaleId > 0) originalMarkedDone else false
            } else {
                false
            }
        )
        KhataRepository.upsertSale(sale)
        finish()
    }

    private fun clearErrors() {
        tilCustomer.error = null
        tilItems.error = null
        tilCost.error = null
        tilSelling.error = null
        tilReceived.error = null
    }

    companion object {
        private const val EXTRA_SALE_ID = "extra_sale_id"

        fun createIntent(context: Context, saleId: Long = -1L): Intent {
            return Intent(context, SaleFormActivity::class.java).putExtra(EXTRA_SALE_ID, saleId)
        }
    }
}

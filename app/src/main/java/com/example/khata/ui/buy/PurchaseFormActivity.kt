package com.example.khata.ui.buy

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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.khata.R
import com.example.khata.presentation.buy.PurchaseFormEvent
import com.example.khata.presentation.buy.PurchaseFormViewModel
import com.example.khata.presentation.common.khataFactory
import com.example.khata.util.MoneyFormat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class PurchaseFormActivity : AppCompatActivity() {

    private val viewModel: PurchaseFormViewModel by viewModels { khataFactory() }

    private lateinit var itemAdapter: PurchaseItemAdapter
    private lateinit var tilName: TextInputLayout
    private lateinit var tilQuantity: TextInputLayout
    private lateinit var tilPrice: TextInputLayout
    private lateinit var etName: TextInputEditText
    private lateinit var etQuantity: TextInputEditText
    private lateinit var etPrice: TextInputEditText
    private lateinit var tvTotalItems: TextView
    private lateinit var tvTotalQuantity: TextView
    private lateinit var tvGrandTotal: TextView
    private lateinit var btnAddItem: MaterialButton
    private lateinit var btnSave: MaterialButton

    private var suppressWatchers = false
    private var didPrefill = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_purchase_form)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.purchase_form_root)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = bars.top, bottom = bars.bottom)
            insets
        }

        bindViews()
        itemAdapter = PurchaseItemAdapter(
            onEdit = { viewModel.startEditItem(it) },
            onRemove = { viewModel.removeItem(it.id) }
        )
        findViewById<RecyclerView>(R.id.rv_purchase_items).apply {
            layoutManager = LinearLayoutManager(this@PurchaseFormActivity)
            adapter = itemAdapter
        }

        val purchaseId = intent.getLongExtra(EXTRA_PURCHASE_ID, -1L)
        if (purchaseId > 0) {
            findViewById<TextView>(R.id.tv_purchase_form_title).setText(R.string.edit_purchase)
        }
        viewModel.load(purchaseId)

        etName.addTextChangedListener(SimpleWatcher {
            if (!suppressWatchers) viewModel.onItemNameChanged(it)
        })
        etQuantity.addTextChangedListener(SimpleWatcher {
            if (!suppressWatchers) viewModel.onItemQuantityChanged(it)
        })
        etPrice.addTextChangedListener(SimpleWatcher {
            if (!suppressWatchers) viewModel.onItemPriceChanged(it)
        })

        findViewById<ImageButton>(R.id.btn_purchase_form_back).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.btn_cancel_purchase).setOnClickListener { finish() }
        btnAddItem.setOnClickListener { viewModel.addOrUpdateItem() }
        btnSave.setOnClickListener {
            viewModel.save { id ->
                getString(R.string.purchase_title_format, id.toInt().coerceAtMost(999))
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        btnSave.isEnabled = !state.isSaving
                        itemAdapter.submitList(state.items)
                        tvTotalItems.text =
                            "${getString(R.string.label_total_items)}: ${state.totalItems}"
                        tvTotalQuantity.text =
                            "${getString(R.string.label_total_quantity)}: ${state.totalQuantity}"
                        tvGrandTotal.text =
                            "${getString(R.string.label_grand_total)}: ${MoneyFormat.rs(state.grandTotal)}"
                        tilName.error = state.nameError
                        tilQuantity.error = state.quantityError
                        tilPrice.error = state.priceError
                        btnAddItem.setText(
                            if (state.editingItemId != -1L) R.string.action_edit else R.string.add_another_item
                        )

                        suppressWatchers = true
                        if (etName.text?.toString() != state.itemName) etName.setText(state.itemName)
                        if (etQuantity.text?.toString() != state.itemQuantity) {
                            etQuantity.setText(state.itemQuantity)
                        }
                        if (etPrice.text?.toString() != state.itemPrice) {
                            etPrice.setText(state.itemPrice)
                        }
                        suppressWatchers = false
                        didPrefill = state.isLoaded
                    }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            PurchaseFormEvent.Saved -> {
                                Toast.makeText(
                                    this@PurchaseFormActivity,
                                    R.string.purchase_saved,
                                    Toast.LENGTH_SHORT
                                ).show()
                                finish()
                            }
                            is PurchaseFormEvent.Error -> {
                                Toast.makeText(
                                    this@PurchaseFormActivity,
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
        tilName = findViewById(R.id.til_item_name)
        tilQuantity = findViewById(R.id.til_item_quantity)
        tilPrice = findViewById(R.id.til_item_price)
        etName = findViewById(R.id.et_item_name)
        etQuantity = findViewById(R.id.et_item_quantity)
        etPrice = findViewById(R.id.et_item_price)
        tvTotalItems = findViewById(R.id.tv_total_items)
        tvTotalQuantity = findViewById(R.id.tv_total_quantity)
        tvGrandTotal = findViewById(R.id.tv_grand_total)
        btnAddItem = findViewById(R.id.btn_add_item)
        btnSave = findViewById(R.id.btn_save_purchase)
    }

    private class SimpleWatcher(private val onChange: (String) -> Unit) : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
        override fun afterTextChanged(s: Editable?) = onChange(s?.toString().orEmpty())
    }

    companion object {
        private const val EXTRA_PURCHASE_ID = "extra_purchase_id"

        fun createIntent(context: Context, purchaseId: Long = -1L): Intent {
            return Intent(context, PurchaseFormActivity::class.java)
                .putExtra(EXTRA_PURCHASE_ID, purchaseId)
        }
    }
}

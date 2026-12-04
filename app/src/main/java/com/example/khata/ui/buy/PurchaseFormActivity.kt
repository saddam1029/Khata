package com.example.khata.ui.buy

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.khata.R
import com.example.khata.data.KhataRepository
import com.example.khata.data.Purchase
import com.example.khata.data.PurchaseItem
import com.example.khata.util.MoneyFormat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class PurchaseFormActivity : AppCompatActivity() {

    private var editingPurchaseId: Long = -1L
    private var originalDateMillis: Long = System.currentTimeMillis()
    private var originalTitle: String = ""
    private var editingLineId: Long = -1L

    private val draftItems = mutableListOf<PurchaseItem>()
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
            onEdit = { item -> loadItemIntoForm(item) },
            onRemove = { item ->
                draftItems.removeAll { it.id == item.id }
                if (editingLineId == item.id) resetItemForm()
                refreshItems()
            }
        )
        findViewById<RecyclerView>(R.id.rv_purchase_items).apply {
            layoutManager = LinearLayoutManager(this@PurchaseFormActivity)
            adapter = itemAdapter
        }

        editingPurchaseId = intent.getLongExtra(EXTRA_PURCHASE_ID, -1L)
        if (editingPurchaseId > 0) {
            findViewById<TextView>(R.id.tv_purchase_form_title).setText(R.string.edit_purchase)
            preload(editingPurchaseId)
        } else {
            refreshItems()
        }

        findViewById<ImageButton>(R.id.btn_purchase_form_back).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.btn_cancel_purchase).setOnClickListener { finish() }
        btnAddItem.setOnClickListener { addOrUpdateItem() }
        findViewById<MaterialButton>(R.id.btn_save_purchase).setOnClickListener { savePurchase() }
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
    }

    private fun preload(id: Long) {
        val purchase = KhataRepository.getPurchase(id) ?: return
        originalDateMillis = purchase.dateMillis
        originalTitle = purchase.title
        draftItems.clear()
        draftItems.addAll(purchase.items)
        refreshItems()
    }

    private fun loadItemIntoForm(item: PurchaseItem) {
        editingLineId = item.id
        etName.setText(item.name)
        etQuantity.setText(item.quantity.toString())
        etPrice.setText(item.totalPrice.toLong().toString())
        btnAddItem.text = getString(R.string.action_edit)
    }

    private fun resetItemForm() {
        editingLineId = -1L
        etName.text = null
        etQuantity.text = null
        etPrice.text = null
        tilName.error = null
        tilQuantity.error = null
        tilPrice.error = null
        btnAddItem.text = getString(R.string.add_another_item)
    }

    private fun addOrUpdateItem() {
        tilName.error = null
        tilQuantity.error = null
        tilPrice.error = null

        val name = etName.text?.toString()?.trim().orEmpty()
        val quantity = etQuantity.text?.toString()?.toIntOrNull() ?: 0
        val price = MoneyFormat.parse(etPrice.text?.toString().orEmpty())

        var valid = true
        if (name.isBlank()) {
            tilName.error = getString(R.string.error_required)
            valid = false
        }
        if (quantity <= 0) {
            tilQuantity.error = getString(R.string.error_invalid_quantity)
            valid = false
        }
        if (etPrice.text.isNullOrBlank() || price <= 0) {
            tilPrice.error = getString(R.string.error_invalid_amount)
            valid = false
        }
        if (!valid) return

        val item = PurchaseItem(
            id = if (editingLineId > 0) editingLineId else KhataRepository.nextId(),
            name = name,
            quantity = quantity,
            totalPrice = price
        )
        val index = draftItems.indexOfFirst { it.id == item.id }
        if (index >= 0) {
            draftItems[index] = item
        } else {
            draftItems.add(item)
        }
        resetItemForm()
        refreshItems()
    }

    private fun refreshItems() {
        itemAdapter.submitList(draftItems.toList())
        val totalQty = draftItems.sumOf { it.quantity }
        val grand = draftItems.sumOf { it.totalPrice }
        tvTotalItems.text = "${getString(R.string.label_total_items)}: ${draftItems.size}"
        tvTotalQuantity.text = "${getString(R.string.label_total_quantity)}: $totalQty"
        tvGrandTotal.text = "${getString(R.string.label_grand_total)}: ${MoneyFormat.rs(grand)}"
    }

    private fun savePurchase() {
        if (draftItems.isEmpty()) {
            Toast.makeText(this, R.string.error_add_at_least_one_item, Toast.LENGTH_SHORT).show()
            return
        }

        val id = if (editingPurchaseId > 0) editingPurchaseId else KhataRepository.nextId()
        val title = if (editingPurchaseId > 0 && originalTitle.isNotBlank()) {
            originalTitle
        } else {
            getString(R.string.purchase_title_format, id.toInt().coerceAtMost(999))
        }

        val purchase = Purchase(
            id = id,
            title = title,
            dateMillis = if (editingPurchaseId > 0) originalDateMillis else System.currentTimeMillis(),
            items = draftItems.toList()
        )
        KhataRepository.upsertPurchase(purchase)
        finish()
    }

    companion object {
        private const val EXTRA_PURCHASE_ID = "extra_purchase_id"

        fun createIntent(context: Context, purchaseId: Long = -1L): Intent {
            return Intent(context, PurchaseFormActivity::class.java)
                .putExtra(EXTRA_PURCHASE_ID, purchaseId)
        }
    }
}

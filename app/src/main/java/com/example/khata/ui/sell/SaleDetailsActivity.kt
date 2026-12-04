package com.example.khata.ui.sell

import android.content.Context
import android.content.Intent
import android.os.Bundle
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
import com.example.khata.domain.model.Sale
import com.example.khata.presentation.common.khataFactory
import com.example.khata.presentation.sell.SaleDetailsViewModel
import com.example.khata.util.DateFormatUtils
import com.example.khata.util.MoneyFormat
import com.example.khata.util.SaleShareFormatter
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class SaleDetailsActivity : AppCompatActivity() {

    private val viewModel: SaleDetailsViewModel by viewModels { khataFactory() }

    private lateinit var tvCustomer: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvItems: TextView
    private lateinit var tvCost: TextView
    private lateinit var tvSelling: TextView
    private lateinit var tvReceived: TextView
    private lateinit var tvRemaining: TextView
    private lateinit var tvProfit: TextView

    private var currentSale: Sale? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_sale_details)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.sale_details_root)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = bars.top, bottom = bars.bottom)
            insets
        }

        bindViews()
        val saleId = intent.getLongExtra(EXTRA_SALE_ID, -1L)
        if (saleId <= 0L) {
            finish()
            return
        }
        viewModel.load(saleId)

        findViewById<ImageButton>(R.id.btn_details_back).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.btn_edit_sale_details).setOnClickListener {
            currentSale?.let { startActivity(SaleFormActivity.createIntent(this, it.id)) }
        }
        findViewById<MaterialButton>(R.id.btn_share_sale).setOnClickListener { shareSale() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.sale.collect { sale ->
                    if (sale == null) {
                        if (currentSale != null) finish()
                        return@collect
                    }
                    currentSale = sale
                    bindSale(sale)
                }
            }
        }
    }

    private fun bindViews() {
        tvCustomer = findViewById(R.id.tv_detail_customer)
        tvDate = findViewById(R.id.tv_detail_date)
        tvStatus = findViewById(R.id.tv_detail_status)
        tvItems = findViewById(R.id.tv_detail_items)
        tvCost = findViewById(R.id.tv_detail_cost)
        tvSelling = findViewById(R.id.tv_detail_selling)
        tvReceived = findViewById(R.id.tv_detail_received)
        tvRemaining = findViewById(R.id.tv_detail_remaining)
        tvProfit = findViewById(R.id.tv_detail_profit)
    }

    private fun bindSale(sale: Sale) {
        tvCustomer.text = sale.customerName
        tvDate.text = DateFormatUtils.format(sale.createdAt)
        tvItems.text = sale.itemsDescription
        tvCost.text = MoneyFormat.rs(sale.totalCost)
        tvSelling.text = MoneyFormat.rs(sale.sellingPrice)
        tvReceived.text = MoneyFormat.rs(sale.receivedAmount)
        tvRemaining.text = MoneyFormat.rs(sale.remainingAmount)
        tvProfit.text = MoneyFormat.rs(sale.profit)

        if (sale.isPending) {
            tvStatus.text = getString(R.string.status_pending)
            tvStatus.setBackgroundResource(R.drawable.bg_status_pending)
            tvStatus.setTextColor(getColor(R.color.warning))
            tvRemaining.setTextColor(getColor(R.color.warning))
        } else {
            tvStatus.text = getString(R.string.status_clear)
            tvStatus.setBackgroundResource(R.drawable.bg_status_clear)
            tvStatus.setTextColor(getColor(R.color.success))
            tvRemaining.setTextColor(
                if (sale.remainingAmount > 0L) getColor(R.color.warning) else getColor(R.color.success)
            )
        }
    }

    private fun shareSale() {
        val sale = currentSale ?: return
        val text = SaleShareFormatter.format(sale, getString(R.string.app_name))
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_sale))
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, getString(R.string.share_sale)))
    }

    companion object {
        private const val EXTRA_SALE_ID = "extra_sale_id"

        fun createIntent(context: Context, saleId: Long): Intent =
            Intent(context, SaleDetailsActivity::class.java).putExtra(EXTRA_SALE_ID, saleId)
    }
}

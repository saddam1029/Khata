package com.example.khata.ui.account

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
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
import com.example.khata.domain.model.DeletedItem
import com.example.khata.presentation.account.DeletedItemsViewModel
import com.example.khata.presentation.common.khataFactory
import kotlinx.coroutines.launch

class DeletedItemsActivity : AppCompatActivity() {

    private val viewModel: DeletedItemsViewModel by viewModels { khataFactory() }
    private lateinit var adapter: DeletedItemsAdapter
    private lateinit var emptyView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_deleted_items)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.deleted_items_root)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = bars.top, bottom = bars.bottom)
            insets
        }

        findViewById<ImageButton>(R.id.btn_deleted_back).setOnClickListener { finish() }
        emptyView = findViewById(R.id.tv_deleted_empty)

        val deletedAdapter = DeletedItemsAdapter { showRecoverDialog(it) }
        adapter = deletedAdapter
        findViewById<RecyclerView>(R.id.rv_deleted_items).apply {
            layoutManager = LinearLayoutManager(this@DeletedItemsActivity)
            this.adapter = deletedAdapter
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.items.collect { items ->
                    adapter.submitList(items)
                    emptyView.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun showRecoverDialog(item: DeletedItem) {
        AlertDialog.Builder(this)
            .setTitle(R.string.deleted_item_dialog_title)
            .setMessage(R.string.deleted_item_dialog_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.recover) { _, _ ->
                viewModel.recover(item)
                Toast.makeText(this, R.string.item_recovered, Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    companion object {
        fun createIntent(context: Context): Intent =
            Intent(context, DeletedItemsActivity::class.java)
    }
}

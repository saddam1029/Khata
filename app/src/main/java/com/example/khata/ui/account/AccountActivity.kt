package com.example.khata.ui.account

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.khata.R
import com.example.khata.util.applyScreenInsets

class AccountActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_account)

        findViewById<View>(R.id.account_root).applyScreenInsets(padBottom = true)

        findViewById<ImageButton>(R.id.btn_account_back).setOnClickListener { finish() }
        findViewById<View>(R.id.card_language).setOnClickListener {
            startActivity(LanguageActivity.createIntent(this))
        }
        findViewById<View>(R.id.card_deleted_items).setOnClickListener {
            startActivity(DeletedItemsActivity.createIntent(this))
        }
        findViewById<View>(R.id.card_add_account).setOnClickListener {
            Toast.makeText(this, R.string.coming_soon, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        fun createIntent(context: Context): Intent =
            Intent(context, AccountActivity::class.java)
    }
}

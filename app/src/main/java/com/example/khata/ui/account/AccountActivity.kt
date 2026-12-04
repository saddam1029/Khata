package com.example.khata.ui.account

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.khata.R
import com.google.android.material.card.MaterialCardView

class AccountActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_account)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.account_root)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = bars.top, bottom = bars.bottom)
            insets
        }

        findViewById<ImageButton>(R.id.btn_account_back).setOnClickListener { finish() }
        findViewById<MaterialCardView>(R.id.card_language).setOnClickListener {
            startActivity(LanguageActivity.createIntent(this))
        }
        findViewById<MaterialCardView>(R.id.card_deleted_items).setOnClickListener {
            startActivity(DeletedItemsActivity.createIntent(this))
        }
        findViewById<MaterialCardView>(R.id.card_add_account).setOnClickListener {
            Toast.makeText(this, R.string.coming_soon, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        fun createIntent(context: Context): Intent =
            Intent(context, AccountActivity::class.java)
    }
}

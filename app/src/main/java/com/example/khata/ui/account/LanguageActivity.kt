package com.example.khata.ui.account

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.khata.R
import com.example.khata.util.applyScreenInsets

class LanguageActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_language)

        findViewById<android.view.View>(R.id.language_root).applyScreenInsets(padBottom = true)

        findViewById<ImageButton>(R.id.btn_language_back).setOnClickListener { finish() }
    }

    companion object {
        fun createIntent(context: Context): Intent =
            Intent(context, LanguageActivity::class.java)
    }
}

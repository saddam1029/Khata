package com.example.khata

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import com.example.khata.ui.buy.BuyFragment
import com.example.khata.ui.history.HistoryFragment
import com.example.khata.ui.home.HomeFragment
import com.example.khata.ui.sell.SellFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private val homeFragment = HomeFragment()
    private val sellFragment = SellFragment()
    private val buyFragment = BuyFragment()
    private val historyFragment = HistoryFragment()
    private var activeFragment: Fragment = homeFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_main)

        applyWindowInsets()
        setupFragments(savedInstanceState)
        setupBottomNavigation()
    }

    private fun applyWindowInsets() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        ViewCompat.setOnApplyWindowInsetsListener(bottomNav) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(bottom = systemBars.bottom)
            insets
        }
    }

    private fun setupFragments(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.nav_host_container, historyFragment, TAG_HISTORY).hide(historyFragment)
                .add(R.id.nav_host_container, buyFragment, TAG_BUY).hide(buyFragment)
                .add(R.id.nav_host_container, sellFragment, TAG_SELL).hide(sellFragment)
                .add(R.id.nav_host_container, homeFragment, TAG_HOME)
                .commit()
            activeFragment = homeFragment
        } else {
            activeFragment = supportFragmentManager.findFragmentByTag(
                savedInstanceState.getString(KEY_ACTIVE_TAG, TAG_HOME)
            ) ?: homeFragment
        }
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = when (activeFragment.tag) {
            TAG_SELL -> R.id.nav_sell
            TAG_BUY -> R.id.nav_buy
            TAG_HISTORY -> R.id.nav_history
            else -> R.id.nav_home
        }

        bottomNav.setOnItemSelectedListener { item ->
            val target = when (item.itemId) {
                R.id.nav_home -> supportFragmentManager.findFragmentByTag(TAG_HOME) ?: homeFragment
                R.id.nav_sell -> supportFragmentManager.findFragmentByTag(TAG_SELL) ?: sellFragment
                R.id.nav_buy -> supportFragmentManager.findFragmentByTag(TAG_BUY) ?: buyFragment
                R.id.nav_history -> supportFragmentManager.findFragmentByTag(TAG_HISTORY) ?: historyFragment
                else -> return@setOnItemSelectedListener false
            }
            switchFragment(target)
            true
        }
    }

    private fun switchFragment(target: Fragment) {
        if (target == activeFragment) return
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
            .hide(activeFragment)
            .show(target)
            .commit()
        activeFragment = target
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_ACTIVE_TAG, activeFragment.tag ?: TAG_HOME)
    }

    companion object {
        private const val TAG_HOME = "home"
        private const val TAG_SELL = "sell"
        private const val TAG_BUY = "buy"
        private const val TAG_HISTORY = "history"
        private const val KEY_ACTIVE_TAG = "active_tag"
    }
}

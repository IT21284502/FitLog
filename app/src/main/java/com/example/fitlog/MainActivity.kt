package com.example.fitlog

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment            // add this import
import com.example.fitlog.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        replaceFragment(Dashboard())

        // make sure binding is initialized (if using ViewBinding)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.bottomNavigationView2.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_dashboard -> replaceFragment(Dashboard())
                R.id.nav_profile -> replaceFragment(Profile())
                R.id.nav_insights -> replaceFragment(Insights())
                R.id.nav_workout -> replaceFragment(Exersice())
                else -> { /* do nothing */ }
            }
            true
        } // ← this closing brace was missing
    }

    private fun replaceFragment(fragment: Fragment) {
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.frameLayout1, fragment)
        fragmentTransaction.commit()
    }
}

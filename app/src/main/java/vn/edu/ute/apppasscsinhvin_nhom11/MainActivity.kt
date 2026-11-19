package vn.edu.ute.apppasscsinhvin_nhom11

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityMainBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.home.HomeFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // Load HomeFragment initially
        if (savedInstanceState == null) {
            loadFragment(HomeFragment.newInstance())
        }

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment.newInstance())
                    true
                }
                R.id.nav_favorites -> {
                    loadFragment(vn.edu.ute.apppasscsinhvin_nhom11.ui.favorites.FavoritesFragment.newInstance())
                    true
                }
                R.id.nav_sell -> {
                    loadFragment(vn.edu.ute.apppasscsinhvin_nhom11.ui.post.PostProductFragment.newInstance())
                    true
                }
                R.id.nav_chat -> {
                    Toast.makeText(this, "Tab Tin nhắn & Trò chuyện (Chuẩn bị triển khai)", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_profile -> {
                    Toast.makeText(this, "Tab Hồ sơ cá nhân (Chuẩn bị triển khai)", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}

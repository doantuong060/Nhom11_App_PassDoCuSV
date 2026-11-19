package vn.edu.ute.apppasscsinhvin_nhom11

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityMainBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.chat.ChatInboxFragment
import vn.edu.ute.apppasscsinhvin_nhom11.ui.favorites.FavoritesFragment
import vn.edu.ute.apppasscsinhvin_nhom11.ui.home.HomeFragment
import vn.edu.ute.apppasscsinhvin_nhom11.ui.post.ChoosePostTypeBottomSheetFragment
import vn.edu.ute.apppasscsinhvin_nhom11.ui.post.PostProductFragment
import vn.edu.ute.apppasscsinhvin_nhom11.ui.profile.ProfileFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Top and horizontal padding for root container (status bar safe)
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)

            // CRITICAL FIX: Ensure BottomNavigationView is padded with systemBars.bottom
            // and dynamically expands its height so the Android system navigation bar
            // (3-button or gesture pill) NEVER covers the bottom navigation items!
            val baseNavHeight = resources.getDimensionPixelSize(R.dimen.bottom_nav_height)
            binding.bottomNavigation.setPadding(0, 0, 0, systemBars.bottom)
            binding.bottomNavigation.layoutParams.height = baseNavHeight + systemBars.bottom
            binding.bottomNavigation.requestLayout()

            insets
        }

        setupBottomNavigation()

        val targetTab = intent.getIntExtra("EXTRA_TARGET_TAB", -1)
        if (targetTab != -1) {
            binding.bottomNavigation.selectedItemId = targetTab
        } else if (savedInstanceState == null) {
            loadFragment(HomeFragment.newInstance())
        }
    }

    private fun setupBottomNavigation() {
        // Ensure custom icons render with their own intrinsic colors and selectors
        binding.bottomNavigation.itemIconTintList = null

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment.newInstance())
                    true
                }
                R.id.nav_favorites -> {
                    loadFragment(FavoritesFragment.newInstance())
                    true
                }
                R.id.nav_sell -> {
                    val bottomSheet = ChoosePostTypeBottomSheetFragment.newInstance(isVerified = true)
                    bottomSheet.onPostSingleSelected = {
                        loadFragment(PostProductFragment.newInstance())
                        binding.bottomNavigation.menu.findItem(R.id.nav_sell)?.isChecked = true
                    }
                    bottomSheet.show(supportFragmentManager, ChoosePostTypeBottomSheetFragment.TAG)
                    false
                }
                R.id.nav_chat -> {
                    loadFragment(ChatInboxFragment.newInstance())
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(ProfileFragment.newInstance())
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

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val targetTab = intent.getIntExtra("EXTRA_TARGET_TAB", R.id.nav_home)
        binding.bottomNavigation.selectedItemId = targetTab
    }
}

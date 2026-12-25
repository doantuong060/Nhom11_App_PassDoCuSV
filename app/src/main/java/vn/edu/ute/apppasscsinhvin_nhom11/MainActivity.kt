package vn.edu.ute.apppasscsinhvin_nhom11

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SessionManager
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityMainBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.admin.AdminDashboardActivity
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
        if (SessionManager.isAdminSession(this)) {
            startActivity(android.content.Intent(this, AdminDashboardActivity::class.java))
            finish()
            return
        }
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val statusBars = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            // Top and horizontal padding for root container (status bar safe)
            v.setPadding(statusBars.left, statusBars.top, statusBars.right, 0)
            insets
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNavigation) { view, insets ->
            val navBars = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            val baseNavHeight = resources.getDimensionPixelSize(R.dimen.bottom_nav_height)
            view.setPadding(0, 0, 0, navBars.bottom)
            val params = view.layoutParams
            if (params.height != baseNavHeight + navBars.bottom) {
                params.height = baseNavHeight + navBars.bottom
                view.layoutParams = params
            }
            WindowInsetsCompat.CONSUMED
        }

        setupBottomNavigation()

        val targetTab = intent.getIntExtra("EXTRA_TARGET_TAB", -1)
        if (targetTab != -1) {
            if (savedInstanceState == null && targetTab == R.id.nav_sell) {
                loadFragment(HomeFragment.newInstance())
            }
            binding.bottomNavigation.selectedItemId = targetTab
        } else if (savedInstanceState == null) {
            loadFragment(HomeFragment.newInstance())
        }

        lifecycleScope.launch(Dispatchers.IO) {
            ProductRepository.syncLocalUserPostsToServer(applicationContext)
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
                    lifecycleScope.launch {
                        val user = vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository.getCurrentUser(this@MainActivity)
                        val isVerified = user?.verificationStatus == "VERIFIED"
                        val bottomSheet = ChoosePostTypeBottomSheetFragment.newInstance(isVerified = isVerified)
                        bottomSheet.onPostSingleSelected = {
                            loadFragment(PostProductFragment.newInstance())
                            binding.bottomNavigation.menu.findItem(R.id.nav_sell)?.isChecked = true
                        }
                        bottomSheet.onPostComboSelected = {
                            startActivity(
                                android.content.Intent(
                                    this@MainActivity,
                                    vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.CreateComboStep1Activity::class.java
                                )
                            )
                        }
                        bottomSheet.onPostBuyerRequestSelected = {
                            startActivity(
                                android.content.Intent(
                                    this@MainActivity,
                                    vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.PostBuyDemandActivity::class.java
                                )
                            )
                        }
                        bottomSheet.show(supportFragmentManager, ChoosePostTypeBottomSheetFragment.TAG)
                    }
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
//Test tap push git

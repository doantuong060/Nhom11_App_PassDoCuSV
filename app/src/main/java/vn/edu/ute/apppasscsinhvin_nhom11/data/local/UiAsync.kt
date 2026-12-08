package vn.edu.ute.apppasscsinhvin_nhom11.data.local

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

fun launchInActivity(
    activity: AppCompatActivity,
    block: suspend CoroutineScope.() -> Unit
): Job {
    return activity.lifecycleScope.launch(block = block)
}

fun launchWithView(
    fragment: Fragment,
    block: suspend CoroutineScope.() -> Unit
): Job? {
    val owner = runCatching { fragment.viewLifecycleOwner }.getOrNull() ?: return null
    return owner.lifecycleScope.launch(block = block)
}

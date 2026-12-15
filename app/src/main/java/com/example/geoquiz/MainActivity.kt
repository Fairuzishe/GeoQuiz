package com.example.geoquiz

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.geoquiz.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    val authViewModel: AuthViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* результат не обязателен для работы приложения */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NotificationHelper.createChannel(this)
        requestNotificationPermissionIfNeeded()

        authViewModel.currentUser.observe(this) { user ->
            if (supportFragmentManager.isStateSaved) return@observe

            val current = supportFragmentManager.findFragmentById(R.id.fragment_container)

            if (user == null) {
                if (current !is LoginFragment && current !is RegisterFragment) {
                    replace(LoginFragment())
                }
            } else {
                if (current is LoginFragment || current is RegisterFragment || current == null) {
                    replace(MenuFragment())

                    // Показываем уведомление один раз при входе/холодном старте
                    if (savedInstanceState == null) {
                        val name = authViewModel.userProfile.value?.nickname?.takeIf { it.isNotBlank() }
                            ?: user.displayName?.takeIf { it.isNotBlank() }
                            ?: user.email?.substringBefore("@")
                            ?: "игрок"
                        NotificationHelper.showLoginNotification(this, name)
                    }
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasPermission(this)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun replace(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commitAllowingStateLoss()
    }

    fun replaceWithBackStack(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}
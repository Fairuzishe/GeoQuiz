package com.example.geoquiz

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [24])
class I_MainActivityNavigationTest {

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        if (FirebaseApp.getApps(context).isEmpty()) {
            val options = FirebaseOptions.Builder()
                .setApplicationId("1:123456:android:test")
                .setApiKey("fake-api-key")
                .setProjectId("fake-project")
                .build()
            FirebaseApp.initializeApp(context, options)
        }
    }

    @Test
    fun coldStart_withoutUser_showsLoginFragment() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.supportFragmentManager.executePendingTransactions()
                val current = activity.supportFragmentManager
                    .findFragmentById(R.id.fragment_container)
                assertTrue("Ожидался LoginFragment", current is LoginFragment)
            }
        }
    }

    @Test
    fun replace_toMenuFragment_showsMenu() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.replace(MenuFragment())
                activity.supportFragmentManager.executePendingTransactions()
                val current = activity.supportFragmentManager
                    .findFragmentById(R.id.fragment_container)
                assertTrue(current is MenuFragment)
            }
        }
    }

    @Test
    fun replaceWithBackStack_backReturnsToPrevious() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.replace(MenuFragment())
                activity.supportFragmentManager.executePendingTransactions()

                activity.replaceWithBackStack(StatsFragment())
                activity.supportFragmentManager.executePendingTransactions()
                assertTrue(
                    activity.supportFragmentManager.findFragmentById(R.id.fragment_container) is StatsFragment
                )

                activity.onBackPressedDispatcher.onBackPressed()
                activity.supportFragmentManager.executePendingTransactions()
                assertTrue(
                    activity.supportFragmentManager.findFragmentById(R.id.fragment_container) is MenuFragment
                )
            }
        }
    }
}
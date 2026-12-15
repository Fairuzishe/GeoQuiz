package com.example.geoquiz

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class I_GameFragmentIntegrationTest {

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApplicationId("1:123:android:test")
                    .setApiKey("fake")
                    .setProjectId("fake")
                    .build()
            )
        }
    }

    @Test
    fun gameFragment_showsQuestionAndOptions() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.replace(GameFragment())
                activity.supportFragmentManager.executePendingTransactions()

                val fragment = activity.supportFragmentManager
                    .findFragmentById(R.id.fragment_container) as GameFragment
                val root = fragment.requireView()

                val title = root.findViewById<android.widget.TextView>(R.id.tvQuestionTitle).text.toString()
                assertTrue("Вопрос не должен быть пустым", title.isNotBlank())
                assertTrue(root.findViewById<android.widget.TextView>(R.id.tvOption0).text.isNotBlank())
            }
        }
    }

    @Test
    fun selectingOption_enablesNextButton() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.replace(GameFragment())
                activity.supportFragmentManager.executePendingTransactions()

                val fragment = activity.supportFragmentManager
                    .findFragmentById(R.id.fragment_container) as GameFragment
                val root = fragment.requireView()

                val next = root.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnNext)
                assertFalse(next.visibility == android.view.View.VISIBLE)

                root.findViewById<com.google.android.material.card.MaterialCardView>(R.id.cardOption0).performClick()
                assertTrue(next.visibility == android.view.View.VISIBLE)
            }
        }
    }
}
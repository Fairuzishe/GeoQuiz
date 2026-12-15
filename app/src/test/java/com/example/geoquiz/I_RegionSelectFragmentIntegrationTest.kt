package com.example.geoquiz

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.android.material.card.MaterialCardView
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class I_RegionSelectFragmentIntegrationTest {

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

    private fun launch(mode: GameMode) =
        launchFragmentInContainer<RegionSelectFragment>(
            themeResId = R.style.Theme_GeoQuiz,
            fragmentArgs = Bundle().apply { putString("mode", mode.name) }
        )

    @Test
    fun defaultDifficulty_isMedium() {
        launch(GameMode.FLAG).use { scenario ->
            scenario.onFragment { fragment ->
                val root = fragment.requireView()
                assertTrue(root.findViewById<android.widget.RadioButton>(R.id.rbMedium).isChecked)
                assertFalse(root.findViewById<android.widget.RadioButton>(R.id.rbEasy).isChecked)
                assertFalse(root.findViewById<android.widget.RadioButton>(R.id.rbHard).isChecked)
            }
        }
    }

    @Test
    fun clickHard_switchesSelectionAndUpdatesTimeInfo() {
        launch(GameMode.FLAG).use { scenario ->
            scenario.onFragment { fragment ->
                val root = fragment.requireView()
                root.findViewById<MaterialCardView>(R.id.cardHard).performClick()

                assertTrue(root.findViewById<android.widget.RadioButton>(R.id.rbHard).isChecked)
                assertFalse(root.findViewById<android.widget.RadioButton>(R.id.rbMedium).isChecked)

                val timeText = root.findViewById<android.widget.TextView>(R.id.tvTimeInfo).text.toString()
                assertEquals("10 сек на вопрос", timeText)
            }
        }
    }

    @Test
    fun timeAttack_mediumShows60Sec() {
        launch(GameMode.TIME_ATTACK).use { scenario ->
            scenario.onFragment { fragment ->
                val root = fragment.requireView()
                val timeText = root.findViewById<android.widget.TextView>(R.id.tvTimeInfo).text.toString()
                assertEquals("60 сек на игру", timeText)
            }
        }
    }

    @Test
    fun clickRegionEurope_updatesSelection() {
        launch(GameMode.FLAG).use { scenario ->
            scenario.onFragment { fragment ->
                val root = fragment.requireView()
                root.findViewById<MaterialCardView>(R.id.cardRegionEurope).performClick()

                val card = root.findViewById<MaterialCardView>(R.id.cardRegionEurope)
                assertTrue(card.strokeWidth > 0)
            }
        }
    }
}
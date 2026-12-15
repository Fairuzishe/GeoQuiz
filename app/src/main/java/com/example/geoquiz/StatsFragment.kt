package com.example.geoquiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.geoquiz.databinding.FragmentStatsBinding

class StatsFragment : Fragment() {
    private var _binding: FragmentStatsBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnBackStats.setOnClickListener { requireActivity().supportFragmentManager.popBackStack() }

        authViewModel.userProfile.observe(viewLifecycleOwner) { p ->
            val profile = p ?: UserProfile()
            val totalCorrect = profile.regionStats.values.sum()
            val totalAll = profile.regionTotal.values.sum()
            val accuracy = if (totalAll > 0) totalCorrect * 100 / totalAll else 0

            binding.tvTotalGames.text = "Всего игр: ${profile.totalGames}"
            binding.tvRecord.text = "Рекорд: ${profile.record}"
            binding.tvAccuracy.text = "Точность: $accuracy%"
            binding.tvStreakStats.text = "Серия: ${profile.streak}"

            fun setRegion(name: String, pb: com.google.android.material.progressindicator.LinearProgressIndicator, tv: android.widget.TextView) {
                val c = profile.regionStats[name] ?: 0
                val t = profile.regionTotal[name] ?: 0
                val pct = if (t > 0) c * 100 / t else 0
                tv.text = "$name: $pct%"
                pb.setProgress(pct, false)
            }
            setRegion("Европа", binding.pbEurope, binding.tvProgressEurope)
            setRegion("Азия", binding.pbAsia, binding.tvProgressAsia)
            setRegion("Америка", binding.pbAmerica, binding.tvProgressAmerica)
            setRegion("Африка", binding.pbAfrica, binding.tvProgressAfrica)
            setRegion("Океан", binding.pbOceania, binding.tvProgressOceania)

            fun setDiff(key: String, label: String, pb: com.google.android.material.progressindicator.LinearProgressIndicator, tv: android.widget.TextView) {
                val c = profile.difficultyStats[key] ?: 0
                val t = profile.difficultyTotal[key] ?: 0
                val pct = if (t > 0) c * 100 / t else 0
                tv.text = "$label: $pct%"
                pb.setProgress(pct, false)
            }
            setDiff("EASY", "Лёгкая", binding.pbEasy, binding.tvProgressEasy)
            setDiff("MEDIUM", "Средняя", binding.pbMedium, binding.tvProgressMedium)
            setDiff("HARD", "Сложная", binding.pbHard, binding.tvProgressHard)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
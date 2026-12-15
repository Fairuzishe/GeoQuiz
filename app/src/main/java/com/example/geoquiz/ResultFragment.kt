package com.example.geoquiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.geoquiz.databinding.FragmentResultBinding

class ResultFragment : Fragment() {
    private var _binding: FragmentResultBinding? = null
    private val binding get() = _binding!!
    private val gameViewModel: GameViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val total = gameViewModel.questionsAnswered
        val correct = gameViewModel.correctAnswers
        val accuracy = if (total > 0) correct * 100 / total else 0
        val mins = gameViewModel.timeElapsed / 60
        val secs = gameViewModel.timeElapsed % 60

        binding.progressAccuracy.setProgress(accuracy, true)
        binding.tvAccuracyPercent.text = "$accuracy%"
        binding.tvCorrect.text = "Верных: $correct/$total"
        binding.tvTime.text = String.format("Время: %d:%02d", mins, secs)
        binding.tvScoreResult.text = "Очки: +${gameViewModel.score}"
        binding.tvStreakResult.text = "Серия: ${gameViewModel.streak}"

        binding.btnPlayAgain.setOnClickListener {
            gameViewModel.resetForNewGame(
                gameViewModel.gameMode,
                gameViewModel.sessionDifficulty,
                gameViewModel.sessionRegion
            )
            (activity as MainActivity).replace(GameFragment())
        }
        binding.btnMenu.setOnClickListener {
            (activity as MainActivity).replace(MenuFragment())
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
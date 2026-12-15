package com.example.geoquiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.geoquiz.databinding.FragmentRegionSelectBinding

class RegionSelectFragment : Fragment() {
    private var _binding: FragmentRegionSelectBinding? = null
    private val binding get() = _binding!!
    private val gameViewModel: GameViewModel by activityViewModels()

    private var gameMode: GameMode = GameMode.FLAG
    private var selectedRegion = "Все"
    private var difficulty = Difficulty.MEDIUM

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegionSelectBinding.inflate(inflater, container, false)
        gameMode = arguments?.getString("mode")?.let { GameMode.valueOf(it) } ?: GameMode.FLAG
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.tvModeTitle.text = when (gameMode) {
            GameMode.FLAG -> "🚩 Угадай флаг"
            GameMode.LANGUAGE -> "💬 Угадай язык"
            GameMode.CAPITAL -> "🏛️ Угадай столицу"
            GameMode.TIME_ATTACK -> "⏱️ Тайм-атака"
        }

        binding.btnBack.setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        val regionCards = mapOf(
            "Все" to binding.cardRegionAll,
            "Европа" to binding.cardRegionEurope,
            "Азия" to binding.cardRegionAsia,
            "Америка" to binding.cardRegionAmerica,
            "Африка" to binding.cardRegionAfrica,
            "Океан" to binding.cardRegionOceania
        )

        fun updateRegions() {
            regionCards.forEach { (name, card) ->
                val sel = name == selectedRegion
                card.setCardBackgroundColor(
                    ContextCompat.getColor(
                        requireContext(),
                        if (sel) android.R.color.holo_blue_light else android.R.color.white
                    )
                )
                card.strokeWidth = if (sel) 6 else 0
                card.strokeColor = ContextCompat.getColor(requireContext(), R.color.primary)
            }
        }

        regionCards.forEach { (name, card) ->
            card.setOnClickListener {
                selectedRegion = name
                updateRegions()
            }
        }
        updateRegions()

        fun updateDifficulty() {
            val map = mapOf(
                Difficulty.EASY to binding.cardEasy,
                Difficulty.MEDIUM to binding.cardMedium,
                Difficulty.HARD to binding.cardHard
            )

            // 1. Синхронизируем RadioButton — вот этого не хватало!
            binding.rbEasy.isChecked = difficulty == Difficulty.EASY
            binding.rbMedium.isChecked = difficulty == Difficulty.MEDIUM
            binding.rbHard.isChecked = difficulty == Difficulty.HARD

            // 2. Красим карточки
            map.forEach { (d, card) ->
                val sel = d == difficulty
                card.strokeWidth = if (sel) 4 else 0
                card.strokeColor = ContextCompat.getColor(requireContext(), R.color.primary)
                card.setCardBackgroundColor(
                    ContextCompat.getColor(
                        requireContext(),
                        if (sel) android.R.color.holo_blue_light else android.R.color.white
                    )
                )
            }

            // 3. Текст с временем
            binding.tvTimeInfo.text = if (gameMode == GameMode.TIME_ATTACK) {
                when (difficulty) {
                    Difficulty.EASY -> "90 сек на игру"
                    Difficulty.MEDIUM -> "60 сек на игру"
                    Difficulty.HARD -> "30 сек на игру"
                }
            } else {
                when (difficulty) {
                    Difficulty.EASY -> "30 сек на вопрос"
                    Difficulty.MEDIUM -> "20 сек на вопрос"
                    Difficulty.HARD -> "10 сек на вопрос"
                }
            }
        }

        binding.cardEasy.setOnClickListener {
            difficulty = Difficulty.EASY
            updateDifficulty()
        }
        binding.cardMedium.setOnClickListener {
            difficulty = Difficulty.MEDIUM
            updateDifficulty()
        }
        binding.cardHard.setOnClickListener {
            difficulty = Difficulty.HARD
            updateDifficulty()
        }

        updateDifficulty() // выставит среднюю по умолчанию и синхронизирует кнопки

        binding.btnStart.setOnClickListener {
            gameViewModel.resetForNewGame(gameMode, difficulty, selectedRegion)
            (activity as MainActivity).replace(GameFragment())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
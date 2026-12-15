package com.example.geoquiz

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.geoquiz.databinding.FragmentGameBinding
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class GameFragment : Fragment() {
    private var _binding: FragmentGameBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()
    private val gameViewModel: GameViewModel by activityViewModels()

    private var timeLeft = 0
    private var currentQuestionIndex = 0
    private var selectedAnswer: String? = null
    private var showResult = false
    private var gameFinished = false

    private lateinit var countries: List<Country>
    private lateinit var langQuestions: List<LanguageQuestion>
    private lateinit var timeAttackQuestions: List<GameQuestion>
    private var currentQuestion: GameQuestion? = null
    private var timerJob: kotlinx.coroutines.Job? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGameBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val gm = gameViewModel.gameMode
        val diff = gameViewModel.difficulty
        val region = gameViewModel.selectedRegion

        timeAttackQuestions = if (gm == GameMode.TIME_ATTACK) generateTimeAttackQuestions(region) else emptyList()
        countries = (if (region == "Все") GameData.countries else GameData.countries.filter { it.region == region }).shuffled()
        langQuestions = GameData.getLanguageQuestionsForRegion(region).shuffled()

        timeLeft = if (gm == GameMode.TIME_ATTACK) {
            when (diff) { Difficulty.EASY -> 90; Difficulty.MEDIUM -> 60; Difficulty.HARD -> 30 }
        } else {
            when (diff) { Difficulty.EASY -> 30; Difficulty.MEDIUM -> 20; Difficulty.HARD -> 10 }
        }

        binding.btnBack.setOnClickListener { timerJob?.cancel(); (activity as MainActivity).replace(MenuFragment()) }
        binding.btnNext.setOnClickListener {
            if (gameViewModel.questionsAnswered + 1 >= gameViewModel.totalQuestions) finishGame()
            else nextQuestion()
        }
        updateScoreUi()
        loadQuestion()
        startTimer()
    }

    private fun startTimer() {
        timerJob = viewLifecycleOwner.lifecycleScope.launch {
            while (!gameFinished && timeLeft > 0 && isAdded) {
                binding.tvTimer.text = String.format("⏱️ %02d:%02d", timeLeft / 60, timeLeft % 60)
                delay(1000)
                if (!showResult) {
                    timeLeft--
                    gameViewModel.timeElapsed++
                }
            }
            if (!gameFinished && timeLeft <= 0) finishGame()
        }
    }

    private fun loadQuestion() {
        showResult = false
        selectedAnswer = null
        binding.cardInfo.visibility = View.GONE
        binding.btnNext.visibility = View.GONE
        hideAllQuestionViews()
        val gm = gameViewModel.gameMode
        currentQuestion = if (gm == GameMode.TIME_ATTACK) {
            if (timeAttackQuestions.isNotEmpty()) timeAttackQuestions[currentQuestionIndex % timeAttackQuestions.size] else null
        } else generateQuestion(gm, countries, langQuestions, currentQuestionIndex)

        val q = currentQuestion ?: return
        when (q.type) {
            GameMode.FLAG, GameMode.TIME_ATTACK -> {
                binding.cardQuestion.setCardBackgroundColor(Color.WHITE)
                binding.tvFlag.visibility = View.VISIBLE
                binding.tvFlag.text = q.country?.flag
                binding.tvQuestionTitle.text = "Какая это страна?"
            }
            GameMode.LANGUAGE -> {
                binding.cardQuestion.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.lang_bg))
                binding.tvLanguage.visibility = View.VISIBLE
                binding.tvLanguage.text = q.langQuestion?.phrase
                binding.tvQuestionTitle.text = "На каком языке здесь говорят?"
            }
            GameMode.CAPITAL -> {
                binding.cardQuestion.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.capital_bg))
                binding.layoutCapital.visibility = View.VISIBLE
                binding.tvCapitalFlag.text = q.country?.flag
                binding.tvCapitalCountry.text = q.country?.name
                binding.tvQuestionTitle.text = "Какая столица у этой страны?"
            }
        }

        val cards = listOf(binding.cardOption0, binding.cardOption1, binding.cardOption2, binding.cardOption3)
        val texts = listOf(binding.tvOption0, binding.tvOption1, binding.tvOption2, binding.tvOption3)
        val marks = listOf(binding.tvMark0, binding.tvMark1, binding.tvMark2, binding.tvMark3)
        val labels = listOf("A", "B", "C", "D")
        cards.forEachIndexed { i, card ->
            card.visibility = if (i < q.options.size) View.VISIBLE else View.GONE
            if (i < q.options.size) {
                val opt = q.options[i]
                texts[i].text = "${labels[i]}) $opt"
                texts[i].setTextColor(Color.BLACK)
                marks[i].visibility = View.GONE
                card.setCardBackgroundColor(Color.WHITE)
                card.strokeWidth = 0
                card.setOnClickListener { onOptionClick(i, opt) }
            }
        }
    }

    private fun hideAllQuestionViews() {
        binding.tvFlag.visibility = View.GONE
        binding.tvLanguage.visibility = View.GONE
        binding.layoutCapital.visibility = View.GONE
    }

    private fun onOptionClick(index: Int, option: String) {
        if (showResult || gameFinished) return
        val q = currentQuestion ?: return
        showResult = true
        selectedAnswer = option
        val isCorrect = option == q.correctAnswer

        if (isCorrect) {
            val points = when (gameViewModel.difficulty) {
                Difficulty.EASY -> 10; Difficulty.MEDIUM -> 20; Difficulty.HARD -> 30
            }
            gameViewModel.score += points + gameViewModel.streak * 5
            gameViewModel.correctAnswers++
            gameViewModel.sessionCorrect++
            gameViewModel.streak++
        } else {
            gameViewModel.wrongAnswers++
            gameViewModel.streak = 0
        }
        gameViewModel.questionsAnswered++
        updateScoreUi()

        val cards = listOf(binding.cardOption0, binding.cardOption1, binding.cardOption2, binding.cardOption3)
        val texts = listOf(binding.tvOption0, binding.tvOption1, binding.tvOption2, binding.tvOption3)
        val marks = listOf(binding.tvMark0, binding.tvMark1, binding.tvMark2, binding.tvMark3)

        q.options.forEachIndexed { i, opt ->
            if (i >= cards.size) return@forEachIndexed
            val sel = opt == selectedAnswer
            val corr = opt == q.correctAnswer
            when {
                sel && corr -> {
                    cards[i].setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.green_correct))
                    texts[i].setTextColor(Color.WHITE)
                    marks[i].text = "✓"; marks[i].setTextColor(Color.WHITE); marks[i].visibility = View.VISIBLE
                }
                sel && !corr -> {
                    cards[i].setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.red_wrong))
                    texts[i].setTextColor(Color.WHITE)
                    marks[i].text = "✗"; marks[i].setTextColor(Color.WHITE); marks[i].visibility = View.VISIBLE
                }
                corr -> {
                    cards[i].setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.green_light))
                    marks[i].text = "✓"; marks[i].setTextColor(Color.WHITE); marks[i].visibility = View.VISIBLE
                }
            }
        }

        if (gameViewModel.gameMode != GameMode.TIME_ATTACK) {
            binding.tvInfo.text = q.infoText
            binding.cardInfo.visibility = View.VISIBLE
            binding.btnNext.visibility = View.VISIBLE
        } else {
            viewLifecycleOwner.lifecycleScope.launch {
                delay(600)
                if (isAdded && !gameFinished) nextQuestion()
            }
        }
    }

    private fun nextQuestion() {
        currentQuestionIndex++
        loadQuestion()
    }

    private fun finishGame() {
        if (gameFinished) return
        gameFinished = true
        timerJob?.cancel()
        authViewModel.updateStats(
            newRecord = gameViewModel.score,
            addGame = true,
            newStreak = gameViewModel.streak,
            sessionRegion = gameViewModel.sessionRegion,
            sessionDifficulty = gameViewModel.sessionDifficulty,
            sessionCorrect = gameViewModel.sessionCorrect,
            questionsAnswered = gameViewModel.questionsAnswered
        )
        (activity as MainActivity).replace(ResultFragment())
    }

    private fun updateScoreUi() {
        binding.tvScore.text = "⭐ ${gameViewModel.score}"
    }

    override fun onDestroyView() { super.onDestroyView(); timerJob?.cancel(); _binding = null }
}
package com.example.geoquiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.geoquiz.databinding.FragmentMenuBinding

class MenuFragment : Fragment() {
    private var _binding: FragmentMenuBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()
    private val gameViewModel: GameViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        authViewModel.userProfile.observe(viewLifecycleOwner) { profile ->
            binding.tvGreeting.text = "Привет, ${profile?.nickname?.ifBlank { "Игрок" } ?: "Игрок"}!"
        }

        binding.btnLogout.setOnClickListener { authViewModel.logout() }

        binding.cardFlag.setOnClickListener { openRegionSelect(GameMode.FLAG) }
        binding.cardLanguage.setOnClickListener { openRegionSelect(GameMode.LANGUAGE) }
        binding.cardCapital.setOnClickListener { openRegionSelect(GameMode.CAPITAL) }
        binding.cardTimeAttack.setOnClickListener { openRegionSelect(GameMode.TIME_ATTACK) }
        binding.cardStats.setOnClickListener { (activity as MainActivity).replaceWithBackStack(StatsFragment()) }
    }

    private fun openRegionSelect(mode: GameMode) {
        gameViewModel.gameMode = mode
        val frag = RegionSelectFragment().apply {
            arguments = Bundle().apply { putString("mode", mode.name) }
        }
        (activity as MainActivity).replaceWithBackStack(frag)
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
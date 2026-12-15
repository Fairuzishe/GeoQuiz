package com.example.geoquiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.geoquiz.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnLogin.setOnClickListener {
            authViewModel.login(binding.etEmail.text.toString().trim(), binding.etPassword.text.toString())
        }
        binding.btnGoRegister.setOnClickListener {
            (activity as MainActivity).replace(RegisterFragment())
        }
        authViewModel.authError.observe(viewLifecycleOwner) { err ->
            binding.tvError.visibility = if (err == null) View.GONE else View.VISIBLE
            binding.tvError.text = err
        }
        authViewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.btnLogin.isEnabled = !loading
            binding.btnGoRegister.isEnabled = !loading
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
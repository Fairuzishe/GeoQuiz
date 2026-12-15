package com.example.geoquiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.geoquiz.databinding.FragmentRegisterBinding

class RegisterFragment : Fragment() {
    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnRegister.setOnClickListener {
            authViewModel.register(
                binding.etEmail.text.toString().trim(),
                binding.etPassword.text.toString(),
                binding.etNickname.text.toString().trim()
            )
        }
        binding.btnGoLogin.setOnClickListener {
            (activity as MainActivity).replace(LoginFragment())
        }
        authViewModel.authError.observe(viewLifecycleOwner) { err ->
            binding.tvError.visibility = if (err == null) View.GONE else View.VISIBLE
            binding.tvError.text = err
        }
        authViewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.btnRegister.isEnabled = !loading
            binding.btnGoLogin.isEnabled = !loading
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
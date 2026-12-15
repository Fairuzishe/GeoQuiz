package com.example.geoquiz

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val usersCollection = FirebaseFirestore.getInstance().collection("users")

    private val _currentUser = MutableLiveData<FirebaseUser?>()
    val currentUser: LiveData<FirebaseUser?> = _currentUser
    private val _userProfile = MutableLiveData<UserProfile?>()
    val userProfile: LiveData<UserProfile?> = _userProfile
    private val _authError = MutableLiveData<String?>()
    val authError: LiveData<String?> = _authError
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        val existing = auth.currentUser
        _currentUser.value = existing // всегда задаём значение, даже null
        if (existing != null) {
            loadProfile(existing.uid)
        }
    }

    private fun loadProfile(uid: String) {
        viewModelScope.launch {
            try {
                val data = usersCollection.document(uid).get().await().data
                if (data != null) {
                    val def = UserProfile()
                    fun parseMap(key: String, default: Map<String, Int>): Map<String, Int> {
                        val raw = data[key] as? Map<*, *> ?: return default
                        return raw.entries.associate { it.key.toString() to ((it.value as? Number)?.toInt() ?: 0) }
                    }
                    _userProfile.value = UserProfile(
                        nickname = data["nickname"] as? String ?: def.nickname,
                        record = (data["record"] as? Number)?.toInt() ?: 0,
                        totalGames = (data["totalGames"] as? Number)?.toInt() ?: 0,
                        streak = (data["streak"] as? Number)?.toInt() ?: 0,
                        regionStats = parseMap("regionStats", def.regionStats),
                        regionTotal = parseMap("regionTotal", def.regionTotal),
                        difficultyStats = parseMap("difficultyStats", def.difficultyStats),
                        difficultyTotal = parseMap("difficultyTotal", def.difficultyTotal)
                    )
                } else _userProfile.value = UserProfile()
            } catch (e: Exception) {
                _authError.value = "Ошибка загрузки профиля: ${e.message}"
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) { _authError.value = "Заполните все поля"; return }
        _isLoading.value = true; _authError.value = null
        viewModelScope.launch {
            try {
                val res = auth.signInWithEmailAndPassword(email, password).await()
                _currentUser.value = res.user
                res.user?.uid?.let { loadProfile(it) }
            } catch (e: Exception) { _authError.value = "Ошибка входа: ${e.message}" }
            finally { _isLoading.value = false }
        }
    }

    fun register(email: String, password: String, nickname: String) {
        if (email.isBlank() || password.isBlank() || nickname.isBlank()) { _authError.value = "Заполните все поля"; return }
        _isLoading.value = true; _authError.value = null
        viewModelScope.launch {
            try {
                val res = auth.createUserWithEmailAndPassword(email, password).await()
                val user = res.user
                if (user != null) {
                    val profile = UserProfile(nickname = nickname)
                    usersCollection.document(user.uid).set(profile).await()
                    _currentUser.value = user
                    _userProfile.value = profile
                }
            } catch (e: Exception) { _authError.value = "Ошибка регистрации: ${e.message}" }
            finally { _isLoading.value = false }
        }
    }

    fun updateStats(
        newRecord: Int, addGame: Boolean, newStreak: Int,
        sessionRegion: String, sessionDifficulty: Difficulty,
        sessionCorrect: Int, questionsAnswered: Int
    ) {
        val user = _currentUser.value ?: return
        val profile = _userProfile.value ?: return

        viewModelScope.launch {
            try {
                val updated = StatsCalculator.updateProfile(
                    profile = profile,
                    newRecord = newRecord,
                    addGame = addGame,
                    newStreak = newStreak,
                    sessionRegion = sessionRegion,
                    sessionDifficulty = sessionDifficulty,
                    sessionCorrect = sessionCorrect,
                    questionsAnswered = questionsAnswered
                )
                usersCollection.document(user.uid).set(updated).await()
                _userProfile.value = updated
            } catch (_: Exception) {
            }
        }
    }

    fun logout() {
        auth.signOut()
        _currentUser.value = null
        _userProfile.value = null
    }
}
package io.github.haku47.fuwari.ui.screens.auth

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.AuthException
import io.github.haku47.fuwari.data.repository.AuthFailureReason
import io.github.haku47.fuwari.data.repository.AuthRepository
import io.github.haku47.fuwari.data.repository.ProgressRepository
import io.github.haku47.fuwari.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode { LOGIN, REGISTER, FORGOT_PASSWORD }

@Immutable
data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val isIndonesian: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val recoveryQuestion: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val progressRepository: ProgressRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val prefs = preferencesRepository.preferencesFlow.first()
            _uiState.update { it.copy(isIndonesian = prefs.language == AppLanguage.ID) }
        }
    }

    fun switchMode(mode: AuthMode) {
        _uiState.update {
            it.copy(
                mode = mode,
                errorMessage = null,
                successMessage = null,
                recoveryQuestion = null
            )
        }
    }

    fun login(identifier: String, password: String, onAuthenticated: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val result = authRepository.login(identifier, password)
            result.onSuccess { user ->
                val snapshot = preferencesRepository.getAccountSnapshot(user.id)
                if (snapshot != null) {
                    progressRepository.importBackupJson(snapshot)
                } else {
                    progressRepository.resetProgress(user.username)
                }
                _uiState.update { it.copy(isLoading = false) }
                onAuthenticated()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = mapError(err, it.isIndonesian))
                }
            }
        }
    }

    fun register(
        username: String,
        email: String,
        password: String,
        confirmPassword: String,
        securityQuestion: String,
        securityAnswer: String,
        onAuthenticated: () -> Unit
    ) {
        val isId = _uiState.value.isIndonesian
        if (password != confirmPassword) {
            _uiState.update {
                it.copy(
                    errorMessage = if (isId) "Konfirmasi password tidak cocok." else "Password confirmation does not match."
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val result = authRepository.register(username, email, password, securityQuestion, securityAnswer)
            result.onSuccess { user ->
                progressRepository.resetProgress(user.username)
                _uiState.update { it.copy(isLoading = false) }
                onAuthenticated()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = mapError(err, it.isIndonesian))
                }
            }
        }
    }

    fun lookupSecurityQuestion(identifier: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val result = authRepository.getSecurityQuestion(identifier)
            result.onSuccess { question ->
                _uiState.update { it.copy(isLoading = false, recoveryQuestion = question) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = mapError(err, it.isIndonesian))
                }
            }
        }
    }

    fun resetPassword(
        identifier: String,
        securityAnswer: String,
        newPassword: String,
        confirmPassword: String
    ) {
        val isId = _uiState.value.isIndonesian
        if (newPassword != confirmPassword) {
            _uiState.update {
                it.copy(
                    errorMessage = if (isId) "Konfirmasi password baru tidak cocok." else "New password confirmation does not match."
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val result = authRepository.resetPassword(identifier, securityAnswer, newPassword)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        mode = AuthMode.LOGIN,
                        recoveryQuestion = null,
                        successMessage = if (it.isIndonesian) {
                            "Password berhasil direset! Silakan masuk."
                        } else {
                            "Password reset successfully! Please sign in."
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = mapError(err, it.isIndonesian))
                }
            }
        }
    }

    fun continueAsGuest(onAuthenticated: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val guest = authRepository.continueAsGuest()
            progressRepository.resetProgress(guest.username)
            _uiState.update { it.copy(isLoading = false) }
            onAuthenticated()
        }
    }

    private suspend fun syncProfileName(username: String) {
        val progress = progressRepository.observeProgress().first()
        progressRepository.updateProfile(username, progress.avatarColorHex)
    }

    private fun mapError(err: Throwable, isId: Boolean): String {
        val reason = (err as? AuthException)?.reason ?: return err.message ?: "Error"
        return when (reason) {
            AuthFailureReason.INVALID_INPUT ->
                if (isId) "Mohon lengkapi semua kolom dengan benar." else "Please complete all fields validly."
            AuthFailureReason.DUPLICATE_ACCOUNT ->
                if (isId) "Username atau email sudah terdaftar." else "Username or email is already registered."
            AuthFailureReason.ACCOUNT_NOT_FOUND ->
                if (isId) "Akun tidak ditemukan." else "Account not found."
            AuthFailureReason.INVALID_CREDENTIALS ->
                if (isId) "Password salah." else "Incorrect password."
            AuthFailureReason.INVALID_RECOVERY_ANSWER ->
                if (isId) "Jawaban pertanyaan keamanan salah." else "Incorrect security answer."
            AuthFailureReason.WEAK_PASSWORD ->
                if (isId) "Password minimal 6 karakter." else "Password must be at least 6 characters."
        }
    }
}

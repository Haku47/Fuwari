package io.github.haku47.fuwari.data.repository

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.haku47.fuwari.core.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "fuwari_auth")

@Immutable
@Serializable
data class AuthUser(
    val id: String,
    val username: String,
    val email: String,
    val isGuest: Boolean = false,
    val createdAtMillis: Long = 0L
)

@Serializable
internal data class LocalAccountRecord(
    val id: String,
    val username: String,
    val email: String,
    val salt: String,
    val passwordHash: String,
    val securityQuestion: String,
    val securityAnswerHash: String,
    val createdAtMillis: Long
)

enum class AuthFailureReason {
    INVALID_INPUT,
    DUPLICATE_ACCOUNT,
    ACCOUNT_NOT_FOUND,
    INVALID_CREDENTIALS,
    INVALID_RECOVERY_ANSWER,
    WEAK_PASSWORD
}

class AuthException(val reason: AuthFailureReason, message: String) : Exception(message)

/**
 * Community-ready authentication contract.
 * Currently backed by [LocalAuthRepository] for 100% offline use;
 * can be swapped with a remote community provider (e.g. Supabase/REST) without UI changes.
 */
interface AuthRepository {
    val currentUser: Flow<AuthUser?>
    suspend fun getCurrentUserSnapshot(): AuthUser?
    suspend fun register(
        username: String,
        email: String,
        password: String,
        securityQuestion: String,
        securityAnswer: String
    ): Result<AuthUser>
    suspend fun login(identifier: String, password: String): Result<AuthUser>
    suspend fun getSecurityQuestion(identifier: String): Result<String>
    suspend fun resetPassword(
        identifier: String,
        securityAnswer: String,
        newPassword: String
    ): Result<Unit>
    suspend fun continueAsGuest(): AuthUser
    suspend fun logout()
}

class LocalAuthRepository(
    private val context: Context,
    private val json: Json
) : AuthRepository {

    private object Keys {
        val ACCOUNTS_JSON = stringPreferencesKey("local_accounts_json")
        val CURRENT_USER_JSON = stringPreferencesKey("current_user_json")
    }

    override val currentUser: Flow<AuthUser?> = context.authDataStore.data.map { prefs ->
        prefs[Keys.CURRENT_USER_JSON]?.let { raw ->
            runCatching { json.decodeFromString<AuthUser>(raw) }.getOrNull()
        }
    }

    override suspend fun getCurrentUserSnapshot(): AuthUser? = currentUser.first()

    override suspend fun register(
        username: String,
        email: String,
        password: String,
        securityQuestion: String,
        securityAnswer: String
    ): Result<AuthUser> = runCatching {
        val cleanUser = username.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanQuestion = securityQuestion.trim()
        val cleanAnswer = securityAnswer.trim().lowercase()

        if (cleanUser.length < 3 || !cleanEmail.contains("@") || cleanQuestion.isBlank() || cleanAnswer.isBlank()) {
            throw AuthException(AuthFailureReason.INVALID_INPUT, "Please complete all fields validly.")
        }
        if (password.length < 6) {
            throw AuthException(AuthFailureReason.WEAK_PASSWORD, "Password must be at least 6 characters.")
        }

        val accounts = loadAccounts().toMutableList()
        if (accounts.any { it.email.equals(cleanEmail, ignoreCase = true) || it.username.equals(cleanUser, ignoreCase = true) }) {
            throw AuthException(AuthFailureReason.DUPLICATE_ACCOUNT, "Username or email is already registered.")
        }

        val salt = PasswordHasher.generateSalt()
        val now = System.currentTimeMillis()
        val record = LocalAccountRecord(
            id = UUID.randomUUID().toString(),
            username = cleanUser,
            email = cleanEmail,
            salt = salt,
            passwordHash = PasswordHasher.hash(password, salt),
            securityQuestion = cleanQuestion,
            securityAnswerHash = PasswordHasher.hash(cleanAnswer, salt),
            createdAtMillis = now
        )
        accounts.add(record)

        val user = record.toAuthUser()
        saveState(accounts, user)
        user
    }

    override suspend fun login(identifier: String, password: String): Result<AuthUser> = runCatching {
        val cleanId = identifier.trim().lowercase()
        if (cleanId.isBlank() || password.isBlank()) {
            throw AuthException(AuthFailureReason.INVALID_INPUT, "Identifier and password are required.")
        }
        val accounts = loadAccounts()
        val match = accounts.firstOrNull {
            it.email.equals(cleanId, ignoreCase = true) || it.username.equals(cleanId, ignoreCase = true)
        } ?: throw AuthException(AuthFailureReason.ACCOUNT_NOT_FOUND, "Account not found.")

        if (!PasswordHasher.verify(password, match.salt, match.passwordHash)) {
            throw AuthException(AuthFailureReason.INVALID_CREDENTIALS, "Incorrect password.")
        }

        val user = match.toAuthUser()
        saveCurrentUser(user)
        user
    }

    override suspend fun getSecurityQuestion(identifier: String): Result<String> = runCatching {
        val cleanId = identifier.trim().lowercase()
        if (cleanId.isBlank()) {
            throw AuthException(AuthFailureReason.INVALID_INPUT, "Enter your email or username.")
        }
        val match = loadAccounts().firstOrNull {
            it.email.equals(cleanId, ignoreCase = true) || it.username.equals(cleanId, ignoreCase = true)
        } ?: throw AuthException(AuthFailureReason.ACCOUNT_NOT_FOUND, "Account not found.")
        match.securityQuestion
    }

    override suspend fun resetPassword(
        identifier: String,
        securityAnswer: String,
        newPassword: String
    ): Result<Unit> = runCatching {
        val cleanId = identifier.trim().lowercase()
        val cleanAnswer = securityAnswer.trim().lowercase()
        if (newPassword.length < 6) {
            throw AuthException(AuthFailureReason.WEAK_PASSWORD, "Password must be at least 6 characters.")
        }

        val accounts = loadAccounts().toMutableList()
        val idx = accounts.indexOfFirst {
            it.email.equals(cleanId, ignoreCase = true) || it.username.equals(cleanId, ignoreCase = true)
        }
        if (idx < 0) {
            throw AuthException(AuthFailureReason.ACCOUNT_NOT_FOUND, "Account not found.")
        }

        val existing = accounts[idx]
        if (!PasswordHasher.verify(cleanAnswer, existing.salt, existing.securityAnswerHash)) {
            throw AuthException(AuthFailureReason.INVALID_RECOVERY_ANSWER, "Incorrect security answer.")
        }

        val newSalt = PasswordHasher.generateSalt()
        accounts[idx] = existing.copy(
            salt = newSalt,
            passwordHash = PasswordHasher.hash(newPassword, newSalt),
            securityAnswerHash = PasswordHasher.hash(cleanAnswer, newSalt)
        )
        saveAccounts(accounts)
    }

    override suspend fun continueAsGuest(): AuthUser {
        val guest = AuthUser(
            id = "guest_local",
            username = "Fuwari Learner",
            email = "offline@fuwari.local",
            isGuest = true,
            createdAtMillis = System.currentTimeMillis()
        )
        saveCurrentUser(guest)
        return guest
    }

    override suspend fun logout() {
        context.authDataStore.edit { prefs ->
            prefs.remove(Keys.CURRENT_USER_JSON)
        }
    }

    private suspend fun loadAccounts(): List<LocalAccountRecord> {
        val raw = context.authDataStore.data.first()[Keys.ACCOUNTS_JSON] ?: return emptyList()
        return runCatching { json.decodeFromString<List<LocalAccountRecord>>(raw) }.getOrDefault(emptyList())
    }

    private suspend fun saveState(accounts: List<LocalAccountRecord>, user: AuthUser) {
        context.authDataStore.edit { prefs ->
            prefs[Keys.ACCOUNTS_JSON] = json.encodeToString(accounts)
            prefs[Keys.CURRENT_USER_JSON] = json.encodeToString(user)
        }
    }

    private suspend fun saveAccounts(accounts: List<LocalAccountRecord>) {
        context.authDataStore.edit { prefs ->
            prefs[Keys.ACCOUNTS_JSON] = json.encodeToString(accounts)
        }
    }

    private suspend fun saveCurrentUser(user: AuthUser) {
        context.authDataStore.edit { prefs ->
            prefs[Keys.CURRENT_USER_JSON] = json.encodeToString(user)
        }
    }

    private fun LocalAccountRecord.toAuthUser() = AuthUser(
        id = id,
        username = username,
        email = email,
        isGuest = false,
        createdAtMillis = createdAtMillis
    )
}

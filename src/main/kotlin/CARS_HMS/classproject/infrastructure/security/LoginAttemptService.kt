package CARS_HMS.classproject.infrastructure.security

import org.springframework.stereotype.Service
import java.time.Instant
import java.util.Locale

@Service
class LoginAttemptService {

    private data class Attempt(
        val failures: Int,
        val lockedUntil: Instant? = null
    )

    private val attempts = mutableMapOf<String, Attempt>()

    private fun key(email: String): String =
        email.trim().lowercase(Locale.ROOT)

    @Synchronized
    fun isLocked(email: String): Boolean {
        val id = key(email)
        val attempt = attempts[id] ?: return false
        val until = attempt.lockedUntil ?: return false

        if (Instant.now().isBefore(until)) {
            return true
        }

        attempts.remove(id)
        return false
    }

    @Synchronized
    fun failed(email: String) {
        if (isLocked(email)) return

        val id = key(email)
        val failures = (attempts[id]?.failures ?: 0) + 1

        attempts[id] = Attempt(
            failures,
            if (failures >= 5)
                Instant.now().plusSeconds(900)
            else null
        )
    }

    @Synchronized
    fun succeeded(email: String) {
        attempts.remove(key(email))
    }
}

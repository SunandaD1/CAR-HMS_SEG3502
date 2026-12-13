package CARS_HMS.classproject.infrastructure.security

import CARS_HMS.classproject.domain.hikermanagement.HikerRepository
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaUserCredentialRepository
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class DatabaseUserDetailsService(
    private val credentials: JpaUserCredentialRepository,
    private val hikers: HikerRepository,
    private val loginAttempts: LoginAttemptService
) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {

        val account = credentials.findByEmailIgnoreCase(username.trim())
            ?: throw UsernameNotFoundException("Invalid credentials")

        val roles = mutableListOf<String>()

        if (account.role == "ADMIN") {
            roles.add("ADMIN")
        } else {
            roles.add("HIKER")

            val hiker = hikers.findById(account.userId)
                ?: throw UsernameNotFoundException("Invalid credentials")

            if (hiker.isOrganizer) {
                roles.add("ORGANIZER")
            }
        }

        return User.withUsername(account.email)
            .password(account.passwordHash)
            .accountLocked(loginAttempts.isLocked(account.email))
            .roles(*roles.toTypedArray())
            .build()
    }
}


package CARS_HMS.classproject.infrastructure.configuration

import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.csrf.CookieCsrfTokenRepository

@Configuration
@EnableWebSecurity
class SecurityConfiguration(private val loginAttempts: CARS_HMS.classproject.infrastructure.security.LoginAttemptService) {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {

        http.csrf { csrf ->
            csrf.csrfTokenRepository(
                CookieCsrfTokenRepository.withHttpOnlyFalse()
            )
        }

        http.authorizeHttpRequests { auth ->
            auth.requestMatchers(
                HttpMethod.GET,
                "/api/hikes",
                "/api/auth/csrf"
            ).permitAll()

            auth.requestMatchers(
                HttpMethod.POST,
                "/api/auth/login",
                "/api/hikers/register"
            ).permitAll()

            auth.requestMatchers("/api/admin/**")
                .hasRole("ADMIN")

            auth.requestMatchers("/api/organizer/**")
                .hasRole("ORGANIZER")

            auth.requestMatchers("/api/hikers/profile").hasRole("HIKER")

            auth.anyRequest().authenticated()
        }

        http.formLogin { login ->
            login.loginProcessingUrl("/api/auth/login")
            login.usernameParameter("email")
            login.passwordParameter("password")

            login.successHandler { _, response, authentication ->
                loginAttempts.succeeded(authentication.name)
                response.status = HttpServletResponse.SC_OK
            }

            login.failureHandler { request, response, _ ->
                request.getParameter("email")?.let { loginAttempts.failed(it) }
                response.status =
                    HttpServletResponse.SC_UNAUTHORIZED
            }
        }

        http.logout { logout ->
            logout.logoutUrl("/api/auth/logout")
            logout.invalidateHttpSession(true)
            logout.clearAuthentication(true)
            logout.deleteCookies("JSESSIONID")

            logout.logoutSuccessHandler { _, response, _ ->
                response.status =
                    HttpServletResponse.SC_NO_CONTENT
            }
        }

        http.exceptionHandling { exceptions ->
            exceptions.authenticationEntryPoint { _, response, _ ->
                response.status =
                    HttpServletResponse.SC_UNAUTHORIZED
            }

            exceptions.accessDeniedHandler { _, response, _ ->
                response.status =
                    HttpServletResponse.SC_FORBIDDEN
            }
        }

        return http.build()
    }
}



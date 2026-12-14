package seg3502.carhms.infrastructure.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler
import seg3502.carhms.adapters.repositories.HikerJpaRepository
import seg3502.carhms.adapters.repositories.UserAccountJpaRepository
import seg3502.carhms.domain.identity.entities.Role

class CarHmsUser(
    val userId: String,
    val hikerId: String?,
    email: String,
    password: String,
    role: Role
) : User(email, password, listOf(SimpleGrantedAuthority("ROLE_" + role.name)))

@Configuration
@EnableWebSecurity
class SecurityConfig {
    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun userDetailsService(
        userAccountJpaRepository: UserAccountJpaRepository,
        hikerJpaRepository: HikerJpaRepository
    ): UserDetailsService = UserDetailsService { email ->
        val account = userAccountJpaRepository.findByEmail(email)
            ?: throw UsernameNotFoundException("User does not exist.")
        val hikerId = hikerJpaRepository.findByUserId(account.id)?.id
        CarHmsUser(account.id, hikerId, account.email, account.password, account.role)
    }

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http.csrf { it.disable() }
        http.authorizeHttpRequests {
            it.requestMatchers("/error").permitAll()
            it.requestMatchers(HttpMethod.GET, "/api/hikes").permitAll()
            it.requestMatchers(HttpMethod.POST, "/api/hikers").permitAll()
            it.requestMatchers(HttpMethod.GET, "/api/hikers").hasRole("ADMINISTRATOR")
            it.requestMatchers(HttpMethod.PUT, "/api/hikers/membership").hasRole("ADMINISTRATOR")
            it.requestMatchers(HttpMethod.PUT, "/api/hikers/certification").hasRole("ADMINISTRATOR")
            it.requestMatchers("/api/reports/**").hasRole("ADMINISTRATOR")
            it.requestMatchers(HttpMethod.GET, "/api/hikes/for-hiker").hasRole("HIKER")
            it.requestMatchers(HttpMethod.POST, "/api/hikes").hasRole("HIKER")
            it.requestMatchers("/api/signups/**", "/api/signups").hasRole("HIKER")
            it.requestMatchers("/api/hikers/me").hasRole("HIKER")
            it.anyRequest().authenticated()
        }
        http.formLogin {
            it.loginProcessingUrl("/api/login")
            it.successHandler { _, response, _ -> response.status = HttpStatus.OK.value() }
            it.failureHandler { _, response, _ -> response.status = HttpStatus.UNAUTHORIZED.value() }
        }
        http.logout {
            it.logoutUrl("/api/logout")
            it.logoutSuccessHandler(HttpStatusReturningLogoutSuccessHandler())
        }
        http.exceptionHandling {
            it.authenticationEntryPoint(HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
        }
        return http.build()
    }
}

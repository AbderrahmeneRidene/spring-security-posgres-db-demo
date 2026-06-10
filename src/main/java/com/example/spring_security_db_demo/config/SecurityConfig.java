package com.example.spring_security_db_demo.config;

import com.example.spring_security_db_demo.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Active @PreAuthorize et @PostAuthorize
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Autorisations sur les requêtes HTTP
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/register", "/css/**", "/js/**").permitAll() // Chemins publics
                .requestMatchers("/h2-console/**").permitAll() // H2 Console publique pour exploration
                .requestMatchers("/admin/**").hasRole("ADMIN") // Limité à ADMIN
                .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN") // Limité à USER ou ADMIN
                .requestMatchers("/superadmin/**").hasRole("SUPER_ADMIN") // Limité au SuperAdmin
                .anyRequest().authenticated()
            )
            // 2. Page de connexion personnalisée
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/user/dashboard", true)
                .permitAll()
            )
            // 3. Page de déconnexion
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/?logout")
                .permitAll()
            )
            // 4. Configuration nécessaire pour la Console H2 (car H2 tourne dans un iframe)
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/h2-console/**")
            )
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

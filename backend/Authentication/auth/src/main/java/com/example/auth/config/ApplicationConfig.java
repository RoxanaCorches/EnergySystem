package com.example.auth.config;

import com.example.auth.entities.Auth;
import com.example.auth.repositories.AuthRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class ApplicationConfig {

    private final AuthRepository authRepository;

    public ApplicationConfig(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> authRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 🔹 Metodă pentru verificarea parolei
    public void checkPassword() {
        String rawPassword = "admin123";
        String dbHashedPassword = "$2a$12$FCmeCx9PuS67ZXYZbzjPfeL1gBGpjSWZT8odko00I.iTpfZIPL9f6";

        PasswordEncoder encoder = passwordEncoder();

        boolean matches = encoder.matches(rawPassword, dbHashedPassword);
        System.out.println("Parola introdusă corespunde hash-ului din DB? " + matches);

        String newEncodedPassword = encoder.encode(rawPassword);
        System.out.println("Hash nou generat pentru 'admin123': " + newEncodedPassword);
    }



}

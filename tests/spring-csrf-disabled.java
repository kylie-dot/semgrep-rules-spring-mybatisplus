package com.example.test;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class CsrfSecurityConfig {

    // ruleid: spring-csrf-disabled
    @Bean
    public SecurityFilterChain badFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().authenticated());
        return http.build();
    }

    // ok: spring-csrf-disabled
    @Bean
    public SecurityFilterChain goodFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/webhook/**"))
            .authorizeHttpRequests(auth -> auth.anyRequest().authenticated());
        return http.build();
    }
}

// Legacy DSL style - also dangerous
class LegacyCsrfConfig {

    // ruleid: spring-csrf-disabled
    @Bean
    public SecurityFilterChain legacyBadChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .authorizeHttpRequests().anyRequest().authenticated();
        return http.build();
    }
}

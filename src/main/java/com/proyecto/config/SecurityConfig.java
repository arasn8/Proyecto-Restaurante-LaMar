package com.proyecto.config;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new PasswordEncoder() {

            BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

            @Override
            public String encode(CharSequence rawPassword) {
                return bcrypt.encode(rawPassword);
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {

                if (encodedPassword.startsWith("$2a$")) {
                    return bcrypt.matches(rawPassword, encodedPassword);
                }

                return rawPassword.toString().equals(encodedPassword);
            }
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .userDetailsService(customUserDetailsService)

            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(
                    "/",
                    "/login",
                    "/menu",
                    "/web/cliente/nuevo",
                    "/web/cliente/guardar",
                    "/css/**",
                    "/js/**",
                    "/images/**"
                ).permitAll()

                // RUTAS POR ROL
                .requestMatchers("/home/admin/**").hasRole("ADMIN")
                .requestMatchers("/home/cliente/**").hasRole("CLIENTE")

                .requestMatchers("/mozo/**").hasRole("MOZO")
                .requestMatchers("/cocina/**").hasRole("COCINERO")

                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .successHandler((request, response, authentication) -> {

                    Set<String> authorities = authentication.getAuthorities()
                            .stream()
                            .map(a -> a.getAuthority())
                            .collect(java.util.stream.Collectors.toSet());

                    if (authorities.contains("ROLE_ADMIN")) {
                        response.sendRedirect("/home/admin");

                    } else if (authorities.contains("ROLE_CLIENTE")) {
                        response.sendRedirect("/home/cliente");

                    } else if (authorities.contains("ROLE_COCINERO")) {
                        response.sendRedirect("/cocina/pedidos");

                    } else if (authorities.contains("ROLE_MOZO")) {
                        response.sendRedirect("/mozo/pedidos");

                    } else {
                        response.sendRedirect("/login?error");
                    }
                })
                .permitAll()
            )

            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )

            .csrf(csrf -> csrf.disable());

        return http.build();
    }
}


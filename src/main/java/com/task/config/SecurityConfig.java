package com.task.config;

import com.task.security.CustomUserDetailsService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;


@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity // <--- CRITICAL: Add this to turn on method-level security if not already present
public class SecurityConfig {
    private final CustomUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // In the SecurityConfig class, add this inside the filterChain method:
        http
                .cors(cors -> cors.configurationSource(request -> {
                    CorsConfiguration config = new CorsConfiguration();
                    config.setAllowedOrigins(java.util.List.of("http://localhost:3000")); // The exact address of the frontend
                    config.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
                    config.setAllowedHeaders(java.util.List.of("*"));
                    config.setAllowCredentials(true); // This line is essential for Session to work
                    return config;
                }))
                .csrf(csrf -> csrf.disable())
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register", "/css/**", "/js/**").permitAll()
                        .requestMatchers("/auth/forgot-password", "/auth/verify-forgot-password-answer","/auth/reset-password").permitAll()
                        // FIX: Allow ANY authenticated user to fetch the user list for task assignment
                        .requestMatchers("/users/get-all-users").authenticated()
                        // --- NEW: Allow ALL authenticated users to upload/delete their own profile image ---
                        .requestMatchers("/users/*/profile-image").authenticated()
                        // لیست کامل و قطعی برای باز کردن تمام منافذ سواگر
                        .requestMatchers(
                                "/auth/register",
                                "/auth/login",
                                "/auth/forgot-password",
                                "/auth/reset-password",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/swagger-resources/**",
                                "/webjars/**",
                                "/configuration/ui",
                                "/configuration/security"
                        ).permitAll()
                      //  .requestMatchers("/projects/**").authenticated()
                                // To this (Let Method Security handle granular access):
                                .requestMatchers("/projects/get-all-projects", "/projects/get-project/*").authenticated()
                                .requestMatchers("/projects/create-project", "/projects/delete-project/*").hasRole("ADMIN")
                                .requestMatchers("/projects/update-project/*").hasRole("ADMIN")

// Keep tasks endpoints open for authenticated users since roles are checked inside TaskController
                                .requestMatchers("/tasks/create-task", "/tasks/update-task/*", "/tasks/change-status/*/**", "/tasks/assign-user/*/**").authenticated()
                                .requestMatchers("/tasks/delete-task/*").hasRole("ADMIN")
                        .requestMatchers("/tasks/**").authenticated()
                        //.requestMatchers("/users/**").authenticated()
                        .requestMatchers("/users/**").hasRole("ADMIN")
                        .requestMatchers("/comments/**").authenticated()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")
                        .anyRequest().authenticated()
                )
                // Add this inside your filterChain configuration in SecurityConfig.java
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            // Return JSON instead of redirecting to an HTML login page
                            response.setStatus(jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"success\":false,\"message\":\"Session expired or unauthorized.\",\"data\":null}");
                        })

                )

               /* .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                );*/
                // Make sure to import this at the top of your SecurityConfig class:
// import jakarta.servlet.http.HttpServletResponse;

                .formLogin(form -> form
                        .loginProcessingUrl("/login") // Tell Spring to intercept POST /login
                        .successHandler((request, response, authentication) -> {
                            // Return 200 OK JSON instead of redirecting
                            response.setStatus(HttpServletResponse.SC_OK);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"success\":true,\"message\":\"Login successful\",\"data\":null}");
                        })
                        .failureHandler((request, response, exception) -> {
                            // Return 401 Unauthorized JSON instead of redirecting
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"success\":false,\"message\":\"Invalid username or password\",\"data\":null}");
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler((request, response, authentication) -> {
                            // Return 200 OK JSON on logout instead of redirecting
                            response.setStatus(HttpServletResponse.SC_OK);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"success\":true,\"message\":\"Logged out successfully\",\"data\":null}");
                        })
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                );

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config
    ) throws Exception {
        return config.getAuthenticationManager();
    }
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
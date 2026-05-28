package com.example.demo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.example.demo.component.CustomAuthSuccessHandler;
import com.example.demo.service.UserDetailsServiceImpl;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;
    @Autowired
    private CustomAuthSuccessHandler customSuccessHandler;
    
    @Bean
    public Argon2PasswordEncoder passwordEncoder() {
        return new Argon2PasswordEncoder(16, 32, 1, 1 << 12, 3);
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // 開発中のみ
            .authorizeHttpRequests(auth -> auth
            	    .requestMatchers("/login", "/user/new", "/user/add", "/css/**", "/style.css", "/js/**", "/images/**", "/test/**")
            	        .permitAll()
            	    .requestMatchers("/tasks", "/tasks/{id}", "/rewards").hasAnyRole("CHILD", "PARENT")
            	    .requestMatchers("/tasks/add/**", "/tasks/edit/**", "/tasks/approve/**", "/task/reject/**", "/account/**").hasRole("PARENT")
            	    .requestMatchers("/rewards/add/**", "/rewards/edit/**", "/rewards/approve/**","/rewards/reject/**", "/rewards/complete/**").hasRole("PARENT")
            	    .requestMatchers("/main/**").hasRole("CHILD")

            	    .anyRequest().authenticated()
            	)

            .formLogin(login -> login
            	    .loginPage("/login")
            	    .loginProcessingUrl("/login/auth")
            	    .usernameParameter("email".toLowerCase())
            	    .passwordParameter("password")
            	    .successHandler((req, res, auth) -> {
            	        var authorities = auth.getAuthorities();
            	        if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_PARENT"))) {
            	            res.sendRedirect("/tasks");
            	        } else {
            	            res.sendRedirect("/main");
            	        }
            	    })
            	    .failureUrl("/login?error")
            	    .permitAll()
            	    .successHandler(customSuccessHandler)
            	)
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
            )
            .userDetailsService(userDetailsService);

        return http.build();
    }
}
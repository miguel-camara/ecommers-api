package com.ecommerce.backend.config;

// import lombok.AllArgsConstructor;
// import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
// import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
// @AllArgsConstructor
public class SecurityConfig {

    // private final JwtAuthFilter jwtAuthFilter;
    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver handlerExceptionResolver;

    @Bean
    public JwtAuthFilter jwtAuthFilter() {
        return new JwtAuthFilter(handlerExceptionResolver);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
        throws Exception {
        return http
            .csrf(AbstractHttpConfigurer::disable)
            // .csrf(csrf -> csrf.disable())
            // .sessionManagement(session ->
            //     session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            // )
            .authorizeHttpRequests(auth ->
                auth
                    .requestMatchers("/api/auth/**")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/products/**")
                    .permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/products/**")
                    .hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/products/**")
                    .hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/products/**")
                    .hasRole("ADMIN")
                    .anyRequest()
                    .authenticated()
            )
            // .authorizeHttpRequests(auth ->
            //     auth
            //         .requestMatchers("/api/auth/**", "/api/products/**")
            //         .permitAll()
            //         .requestMatchers(HttpMethod.POST, "/api/products/**")
            //         .hasAuthority("ADMIN")
            //         .anyRequest()
            //         .authenticated()
            // )
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(
                jwtAuthFilter(),
                UsernamePasswordAuthenticationFilter.class
            )
            .build();

        /*

                return http
                               .csrf(AbstractHttpConfigurer::disable)
                               .authorizeHttpRequests(auth -> auth
                                       .requestMatchers(
                                               "/api/auth/**",
                                               "/v3/api-docs/**",
                                               "/swagger-ui/**",
                                               "/swagger-ui.html",
                                               "/proxy/**",
                                               "/actuator/**"
                                       ).permitAll()
                                       //.hasAuthority("ADMIN")
                                       .anyRequest().authenticated()
                               )
                               .sessionManagement(session ->
                                       session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                               )
                               .authenticationProvider(authenticationProvider)
                               .addFilterBefore(jwtAuthFilter(), UsernamePasswordAuthenticationFilter.class)
                               .build();

                */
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

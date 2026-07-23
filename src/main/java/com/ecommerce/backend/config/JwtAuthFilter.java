package com.ecommerce.backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
// import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
// import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

// @RequiredArgsConstructor
// @Component
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsService userDetailsService;

    private HandlerExceptionResolver handlerExceptionResolver;

    @Autowired
    public JwtAuthFilter(HandlerExceptionResolver handlerExceptionResolver) {
        this.handlerExceptionResolver = handlerExceptionResolver;
    }

    @Override
    protected void doFilterInternal(
        @NonNull HttpServletRequest request,
        @NonNull HttpServletResponse response,
        @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        final String token;
        final String email;

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);
            return;
        }

        try {
            token = authHeader.substring(7);
            email = jwtService.extractEmail(token);

            if (
                email == null ||
                SecurityContextHolder.getContext().getAuthentication() != null
            ) {
                log.debug("The JWT doesn't contains a email");
                // SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            UserDetails userDetails = userDetailsService.loadUserByUsername(
                email
            );

            boolean isTokenValid = jwtService.isTokenValid(token, userDetails);
            boolean isTokenExpired = jwtService.isTokenExpired(token);
            // boolean canBeRenewed = jwtService.canTokenBeRenewed(token);
            System.out.println("-------JWT-------------------------");
            System.out.println(userDetails.getUsername());
            System.out.println(isTokenValid);
            System.out.println("--------------------------------");

            if (!isTokenValid) {
                log.debug("The JWT is not valid");
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }
            // if (!isTokenValid || (isTokenExpired && !canBeRenewed)) {
            //     log.debug("The JWT is not valid");
            //     SecurityContextHolder.clearContext();
            //     filterChain.doFilter(request, response);
            //     return;
            // }

            if (isTokenExpired) {
                log.debug("The JWT is expired and is going to be renewed");
                String newToken = jwtService.renewToken(token, userDetails);
                response.setHeader("Authorization", "Bearer " + newToken);
            }

            UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    userDetails.getAuthorities()
                );

            authToken.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request)
            );

            SecurityContextHolder.getContext().setAuthentication(authToken);
        } catch (Exception e) {
            log.error("Error processing JWT: {}", e.getMessage());
            // handlerExceptionResolver.resolveException(
            //     request,
            //     response,
            //     null,
            //     e
            // );
        }

        filterChain.doFilter(request, response);
    }
}

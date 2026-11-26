
package com.attendance.attendance_management.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.attendance.attendance_management.entity.User;
import com.attendance.attendance_management.repository.UserRepository;
import com.attendance.attendance_management.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository) {

        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // Get Authorization Header
        String authHeader = request.getHeader("Authorization");

        // Check Bearer Token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {

            // Extract Username
            String username = jwtService.extractUsername(token);

            // Check User Authentication
            if (username != null
                    && SecurityContextHolder.getContext()
                            .getAuthentication() == null) {

                User user = userRepository.findByUsername(username)
                        .orElse(null);

                // Debug statements
                System.out.println("JWT USERNAME: " + username);
                System.out.println("USER FOUND: " + (user != null));

                if (user != null
                        && jwtService.validateToken(token, username)) {

                    // Create UserDetails
                    UserDetails userDetails =
                            org.springframework.security.core.userdetails.User
                                    .withUsername(user.getUsername())
                                    .password(user.getPassword())
                                    .authorities("ROLE_" + user.getRole())
                                    .build();

                    // Create Authentication
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    // Set Security Context
                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);

                    System.out.println("JWT AUTHENTICATION SUCCESSFUL");
                    System.out.println("USER ROLE: " + user.getRole());
                }
            }

        } catch (RuntimeException ex) {
            System.out.println("JWT AUTHENTICATION ERROR:");
            ex.printStackTrace();
        }

        filterChain.doFilter(request, response);
    }
}


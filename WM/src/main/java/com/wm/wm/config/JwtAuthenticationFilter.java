
        package com.wm.wm.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        System.out.println("===== JWT FILTER CALLED =====");

        String authHeader = request.getHeader("Authorization");

        // No Authorization header
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {

            System.out.println("NO VALID AUTHORIZATION HEADER");

            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        System.out.println("AUTH HEADER FOUND");
        System.out.println("TOKEN RECEIVED = " + !token.isBlank());

        try {

            System.out.println("===== JWT TRY BLOCK =====");

            boolean valid = jwtService.isTokenValid(token);

            System.out.println("JWT VALID = " + valid);

            if (valid) {

                Long userId =
                        jwtService.extractUserId(token);

                String email =
                        jwtService.extractEmail(token);

                String role =
                        jwtService.extractRole(token);

                Long communityId =
                        jwtService.extractCommunityId(token);

                System.out.println("===== JWT DETAILS =====");
                System.out.println("JWT USER ID = " + userId);
                System.out.println("JWT EMAIL = " + email);
                System.out.println("JWT ROLE = " + role);
                System.out.println("JWT COMMUNITY ID = " + communityId);
                System.out.println("=======================");

                if (userId == null) {
                    throw new RuntimeException(
                            "JWT user ID is null"
                    );
                }

                if (role == null || role.isBlank()) {
                    throw new RuntimeException(
                            "JWT role is null or empty"
                    );
                }

                SimpleGrantedAuthority authority =
                        new SimpleGrantedAuthority(
                                "ROLE_" + role
                        );

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userId,
                                null,
                                List.of(authority)
                        );

                authentication.setDetails(email);

                SecurityContextHolder
                        .getContext()
                        .setAuthentication(authentication);

                System.out.println(
                        "AUTH PRINCIPAL = " +
                                SecurityContextHolder
                                        .getContext()
                                        .getAuthentication()
                                        .getPrincipal()
                );

                System.out.println(
                        "AUTHENTICATION SET SUCCESSFULLY"
                );

            } else {

                System.out.println(
                        "JWT TOKEN IS INVALID OR EXPIRED"
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "===== JWT AUTHENTICATION ERROR ====="
            );

            System.out.println(
                    "ERROR MESSAGE = " +
                            e.getMessage()
            );

            e.printStackTrace();

            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}


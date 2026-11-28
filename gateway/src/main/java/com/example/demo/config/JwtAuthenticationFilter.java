
package com.example.demo.config;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Value("${jwt.secret}")
    private String secret;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Base64.getDecoder().decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getRequestURI();

        boolean skipAuth =
                path.equals("/gateway/auth")
                || path.startsWith("/gateway/auth/")
                || path.equals("/auth")
                || path.startsWith("/auth/");

        boolean skipCertificateVerification =
                HttpMethod.GET.matches(request.getMethod())
                && path.startsWith("/gateway/certificates/verify/");

        boolean skip = skipAuth || skipCertificateVerification;

        System.out.println(">>> REQUEST PATH: " + path);
        System.out.println(">>> JWT FILTER SKIPPED: " + skip);

        return skip;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        System.out.println(
                ">>> JWT FILTER CALLED: " + request.getRequestURI()
        );

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            SecurityContextHolder.clearContext();
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Missing or invalid Authorization header"
            );
            return;
        }

        String token = header.substring(7).trim();

        if (token.isEmpty()) {
            SecurityContextHolder.clearContext();
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "JWT token is empty"
            );
            return;
        }

        try {

            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String email = claims.getSubject();
            String role = claims.get("role", String.class);

            if (email == null || email.isBlank()
                    || role == null || role.isBlank()) {
                throw new IllegalArgumentException(
                        "JWT email or role is missing"
                );
            }

            role = role.trim().toUpperCase(Locale.ROOT);

            if (role.startsWith("ROLE_")) {
                role = role.substring(5);
            }

            if (!role.equals("USER") && !role.equals("ADMIN")) {
                throw new IllegalArgumentException(
                        "Invalid JWT role"
                );
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(
                                    new SimpleGrantedAuthority("ROLE_" + role)
                            )
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            System.out.println(">>> JWT VALIDATED FOR: " + email);
            System.out.println(">>> USER AUTHORITY: ROLE_" + role);

            filterChain.doFilter(request, response);

        } catch (JwtException | IllegalArgumentException e) {

            SecurityContextHolder.clearContext();

            System.out.println(
                    ">>> JWT VALIDATION FAILED: "
                    + e.getClass().getSimpleName()
            );

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or expired JWT token"
            );
        }
    }
}

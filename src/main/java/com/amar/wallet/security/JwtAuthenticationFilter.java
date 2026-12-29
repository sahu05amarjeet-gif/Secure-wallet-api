package com.amar.wallet.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final CustomUserDetailService customUserDetailService;

    private final JwtService jwtService;

    public JwtAuthenticationFilter(CustomUserDetailService customUserDetailService, JwtService jwtService) {
        this.customUserDetailService = customUserDetailService;
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authUser = request.getHeader("Authorization");

        if (authUser == null || !authUser.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String strippedBearerToken = authUser.substring(7); // Removes the prefix and keeps the JWT
        String userEmail; // Always declare it outside the try/catch scope, so that the code right after try/catch will be able to use it.
        try {
            userEmail = jwtService.extractUserEmail(strippedBearerToken);
        } catch (JwtException | IllegalArgumentException ex) {
            filterChain.doFilter(request, response);
            return;
        }
        if (userEmail != null && !userEmail.isBlank() && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                UserDetails userDetails = customUserDetailService.loadUserByUsername(userEmail);
                if (jwtService.isTokenValid(strippedBearerToken, userDetails) && userDetails.isEnabled()) {
                    // this makes the authentication = true
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request)); // Attaches the clients IP address to the authentication object.
                    SecurityContextHolder.getContext().setAuthentication(authentication); // Now SecurityContextHolder knows that the user is authenticated.
                }
            } catch (UsernameNotFoundException ex) {
                // Catches the exception where user is deleted from the database.
            }
        }
        filterChain.doFilter(request, response); //Continue the chain filtering.
    }
}

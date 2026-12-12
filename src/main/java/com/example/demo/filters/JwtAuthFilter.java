package com.example.demo.filters;

import com.example.demo.services.jwt.UserService;
import com.example.demo.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (!StringUtils.isEmpty(authHeader) && StringUtils.startsWith(authHeader, "Bearer ")) {
            String jwt = authHeader.substring(7).trim();
            if (!this.isValidJwtFormat(jwt)) {
                this.logger.warn("Invalid JWT format - skipping authentication (as guest user) for request: " + request.getRequestURI());
                filterChain.doFilter(request, response);
            } else {
                try {
                    String username = this.jwtUtil.extractUsername(jwt);
                    if (StringUtils.isNotEmpty(username) && SecurityContextHolder.getContext().getAuthentication() == null) {
                        UserDetails userDetails = this.userService.userDetailsService().loadUserByUsername(username);
                        if (userDetails.isEnabled() && this.jwtUtil.isTokenValid(jwt, userDetails)) {
                            SecurityContext context = SecurityContextHolder.createEmptyContext();
                            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                            authenticationToken.setDetails((new WebAuthenticationDetailsSource()).buildDetails(request));
                            context.setAuthentication(authenticationToken);
                            SecurityContextHolder.setContext(context);
                        }
                    }
                } catch (Exception e) {
                    this.logger.error("JWT processing failed: " + e.getMessage());
                }

                filterChain.doFilter(request, response);
            }
        } else {
            filterChain.doFilter(request, response);
        }
    }

    private boolean isValidJwtFormat(String token) {
        if (token != null && !token.trim().isEmpty()) {
            long dotCount = token.chars().filter((ch) -> ch == 46).count();
            return dotCount == 2;
        } else {
            return false;
        }
    }
}
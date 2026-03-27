package com.ecommerce.flipkartclone.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor          // Lombok generates constructor for final fields
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // OncePerRequestFilter guarantees this runs exactly once per HTTP request

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;  // Spring calls our UserServiceImpl

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain          // the rest of the filter chain
    ) throws ServletException, IOException {

        // 1. Grab the Authorization header
        final String authHeader = request.getHeader("Authorization");

        // 2. If missing or doesn't start with "Bearer ", skip — let SecurityConfig decide
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extract the token (everything after "Bearer ")
        final String jwt = authHeader.substring(7);

        // 4. Extract email from the token (may throw if token is malformed)
        final String userEmail = jwtService.extractUsername(jwt);

        // 5. Only authenticate if we got an email AND no auth is set yet in this request
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // 6. Load full user from DB using the email
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            // 7. Validate token — checks signature + expiry
            if (jwtService.isTokenValid(jwt, userDetails)) {

                // 8. Create an auth token — this is what Spring Security understands
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,                          // credentials null (already validated)
                                userDetails.getAuthorities()   // roles like ROLE_CUSTOMER
                        );

                // 9. Attach request details (IP, session) to the auth object
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // 10. Tell Spring Security — "this user is authenticated for this request"
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 11. Pass to the next filter (or controller if this was the last filter)
        filterChain.doFilter(request, response);
    }
}
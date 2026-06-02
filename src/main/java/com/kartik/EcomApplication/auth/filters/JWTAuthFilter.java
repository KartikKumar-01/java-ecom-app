package com.kartik.EcomApplication.auth.filters;

import com.kartik.EcomApplication.auth.services.CustomUserDetailsService;
import com.kartik.EcomApplication.util.JWTUtil;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JWTAuthFilter extends OncePerRequestFilter {

    private final JWTUtil jwtUtil;
    private final CustomUserDetailsService customUserDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        if(request.getServletPath().startsWith("/auth")){
            filterChain.doFilter(request, response);
            return;
        }

        try {

            String authHeader =
                    request.getHeader("Authorization");

            if(authHeader == null ||
                    !authHeader.startsWith("Bearer ")){

                filterChain.doFilter(request, response);
                return;
            }

            String token = authHeader.substring(7);

            if(!jwtUtil.isAccessToken(token)){

                filterChain.doFilter(request, response);
                return;
            }

            UUID userId = UUID.fromString(jwtUtil.extractUserId(token));

            if(userId != null && SecurityContextHolder
                            .getContext()
                            .getAuthentication() == null
            ){
                UserDetails userDetails = customUserDetailsService.loadUserById(userId);

                if(jwtUtil.validateAccessToken(
                        userId,
                        userDetails,
                        token
                )){

                    UsernamePasswordAuthenticationToken
                            authenticationToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authenticationToken.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(authenticationToken);
                }
            }

        } catch (ExpiredJwtException e) {
            logger.warn("JWT expired");
        }
        catch (JwtException e) {
            logger.warn("Invalid JWT");
        }
        catch (Exception e) {
            SecurityContextHolder.clearContext();
            logger.error("Unexpected authentication error", e);
        }

        filterChain.doFilter(request, response);
    }
}

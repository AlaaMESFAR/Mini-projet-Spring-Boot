package spring.stages.security;

import java.io.IOException;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Not a @Component: Spring Boot would also run it on the Thymeleaf pages
public class JwtTokenFilter extends OncePerRequestFilter {

    private static final String PREFIXE = "Bearer ";

    private final JwtUtil jwtUtil;

    public JwtTokenFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);
        if (token != null) {
            try {
                SecurityContextHolder.getContext().setAuthentication(jwtUtil.getAuthentication(token));
            } catch (JwtException | IllegalArgumentException e) {
                // Bad token: nobody is logged in, so Spring Security will answer 401
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }

    // The header is "Authorization: Bearer <token>"
    private String resolveToken(HttpServletRequest request) {
        String entete = request.getHeader("Authorization");
        if (entete != null && entete.startsWith(PREFIXE)) {
            return entete.substring(PREFIXE.length());
        }
        return null;
    }
}

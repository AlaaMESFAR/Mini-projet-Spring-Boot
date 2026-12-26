package spring.stages.security;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    private static final long DUREE_EN_MS = 60 * 60 * 1000; // 1 hour
    private static final int TAILLE_MIN_SECRET = 32;

    private final Key cle;

    // Without a good secret, the application does not start
    public JwtUtil(@Value("${JWT_SECRET:}") String secret) {
        byte[] octets = secret.getBytes(StandardCharsets.UTF_8);
        if (octets.length < TAILLE_MIN_SECRET) {
            throw new SecretInvalideException("JWT_SECRET est absent ou trop court.");
        }
        cle = Keys.hmacShaKeyFor(octets);
    }

    public String generateToken(String username, List<String> roles) {
        Date maintenant = new Date();
        return Jwts.builder()
                .setSubject(username)
                .claim("roles", String.join(",", roles))
                .setIssuedAt(maintenant)
                .setExpiration(new Date(maintenant.getTime() + DUREE_EN_MS))
                .signWith(cle)
                .compact();
    }

    // parseClaimsJws checks the signature and the expiration date.
    // It throws a JwtException if the token is not valid.
    public Authentication getAuthentication(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(cle)
                .build()
                .parseClaimsJws(token)
                .getBody();

        List<GrantedAuthority> authorities = new ArrayList<>();
        for (String role : claims.get("roles", String.class).split(",")) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
        }
        return new UsernamePasswordAuthenticationToken(claims.getSubject(), null, authorities);
    }
}

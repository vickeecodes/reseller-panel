package com.reseller.panel.config;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import com.reseller.panel.entity.enums.Role;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {

    // ✅ Strong Secret Key (Auto-generated, 256-bit safe)
    private final Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
//✅ Token Generate
    // 
    public String generateToken(String username, Role role) {
        return Jwts.builder()
                   .setSubject(username)
                   .claim("role", role.name())  // important
                   .setIssuedAt(new Date())
                   .setExpiration(new Date(System.currentTimeMillis() + 3600000))
                   .signWith(SignatureAlgorithm.HS256, key)
                   .compact();
    }

    // ✅ Username Extract
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // ✅ Token Validate
    public boolean validateToken(String token, String username) {
        String extractedUsername = extractUsername(token);
        return (extractedUsername.equals(username) && !isTokenExpired(token));
    }

    // ✅ Expiry Check
    private boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    // ✅ All Claims Extract
    Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}

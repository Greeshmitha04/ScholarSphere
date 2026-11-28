package com.scholarsphere.authservice;
import io.jsonwebtoken.*; import io.jsonwebtoken.security.Keys; import javax.crypto.SecretKey; import java.util.*; import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Service;
@Service public class JwtService {
 private final SecretKey key;
 public JwtService(@Value("${jwt.secret}") String secret){key=Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));}
 public String generate(AppUser u){long now=System.currentTimeMillis();return Jwts.builder().subject(u.getEmail()).claim("role",u.getRole()).claim("userId",u.getId()).issuedAt(new Date(now)).expiration(new Date(now+3600000)).signWith(key).compact();}
 public Claims parse(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();}
}

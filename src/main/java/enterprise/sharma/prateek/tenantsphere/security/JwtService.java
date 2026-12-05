package enterprise.sharma.prateek.tenantsphere.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final SecretKey key;
	private final long expiration;

	public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration}") long expiration) {

		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

		this.expiration = expiration;
	}

	public String generateToken(UserPrincipal user) {

		Date now = new Date();

		return Jwts.builder().subject(user.getUsername()).claim("userId", user.getUserId())
				.claim("tenantId", user.getTenantId()).claim("name", user.getName()).claim("role", user.getRole())
				.issuedAt(now).expiration(new Date(now.getTime() + expiration)).signWith(key).compact();
	}

	public Claims extractClaims(String token) {

		return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
	}

}

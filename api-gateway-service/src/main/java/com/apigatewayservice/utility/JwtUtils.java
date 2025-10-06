package com.apigatewayservice.utility;

import java.security.Key;
import java.util.Date;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtils {

	private final String secretKey = "mahabharatramayanyuddhamahabharatramayanyuddha"; // >= 256 bits
	private final Key key = Keys.hmacShaKeyFor(secretKey.getBytes());

	// Extract username from token
	public String extractUsername(String token) {
		return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().getSubject();
	}

	// Validate token against username and expiration
	public boolean validateToken(String token, String username) {
		try {
			String extracted = extractUsername(token);
			Date expiration = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody()
					.getExpiration();

			return extracted.equals(username) && expiration.after(new Date());
		} catch (Exception e) {
			return false;
		}
	}
}

package com.example.screenwriting.screenplay.util;

import java.util.Base64;
import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import com.example.screenwriting.screenplay.entity.User;
import com.example.screenwriting.screenplay.repository.UserRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {
	
	private final String SECRET_KEY = "rqMf9eAHFO63YWoW0AxqPca4V93pCCSJugemf7W6OmI=";
	 @Autowired
	 private UserRepository userRepository;
	
	 //first create a token
	 public String generateToken(String email) {
			User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("User not found from Token, JWtUtil, and its email: " + email));

			SecretKey key = Keys.hmacShaKeyFor(Base64.getEncoder().encode(SECRET_KEY.getBytes()));

			return Jwts.builder()
				.setSubject(user.getEmail())
				.claim("email", user.getEmail())
				.claim("roles", user.getRoles())
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10))
				.signWith(SignatureAlgorithm.HS256, SECRET_KEY)
				.compact();
		}  
	
	
	public String extractUsername(String token) {
		Claims claims = Jwts.parser()
			.setSigningKey(Base64.getDecoder().decode(SECRET_KEY))
			.parseClaimsJws(token)
			.getBody();

		String email = claims.get("email", String.class);
		System.out.println("Extracted email from token: " + email); // Add this line for debugging
		return email;
	}
	
	 private boolean isTokenExpired(String token) {
	        return extractExpiration(token).before(new Date());
	    }

	  
	 private Date extractExpiration(String token) {
	        return extractClaim(token, Claims::getExpiration);
	    }
	 
	 public boolean validateToken(String token) {
	        try {
	            extractAllClaims(token);
	            return true;
	        } catch (Exception e) {
	            return false;
	        }
	    }
	
	 private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	 private Claims extractAllClaims(String token) {
	        return Jwts.parser()
	                .setSigningKey(SECRET_KEY)
	                .parseClaimsJws(token)
	                .getBody();
	    }
	 
	 public Long extractUserId(String token) {
			String email = extractUsername(token); // Call the method to extract email
			System.out.println("Extracted email: " + email); // Log the email to see if it's correct
			User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
			return user.getId();
		}


    
}

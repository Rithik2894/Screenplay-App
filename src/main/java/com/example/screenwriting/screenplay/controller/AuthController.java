package com.example.screenwriting.screenplay.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.screenwriting.screenplay.dto.LoginRequest;
import com.example.screenwriting.screenplay.entity.Role;
import com.example.screenwriting.screenplay.entity.User;
import com.example.screenwriting.screenplay.repository.UserRepository;
import com.example.screenwriting.screenplay.util.JwtUtil;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/auth")
public class AuthController {
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private JwtUtil jwtUtil;
	
	@Autowired
    private AuthenticationManager authenticationManager;
    
	
	@PostMapping("/register")
	public ResponseEntity<String> resgiterUser(@RequestBody User user){
		 if(userRepository.findByEmail(user.getEmail()).isPresent()) {
			 return ResponseEntity.badRequest().body("Email Already Exists");
		 }
		 
		 user.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
		 
		 if(user.getRoles().isEmpty()) {
			 user.getRoles().add(Role.ADMIN);
		 }
		 
	     userRepository.save(user);
		 
		 
		return ResponseEntity.ok("Registered Succesfully");
		
	}
	
	@PostMapping("/login")
	public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
	    Authentication authentication = authenticationManager.authenticate(
	            new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

	    if (authentication.isAuthenticated()) {
	        String jwt = jwtUtil.generateToken(loginRequest.getEmail());

	        // ✅ Fetch the user to extract ID
	        User user = userRepository.findByEmail(loginRequest.getEmail())
	                .orElseThrow(() -> new RuntimeException("User not found"));

	        Map<String, Object> response = new HashMap<>();
	        response.put("token", jwt);
	        response.put("userId", user.getId()); // ✅ Include userId in response

	        return ResponseEntity.ok(response);
	    }

	    return ResponseEntity
	            .status(HttpStatus.UNAUTHORIZED)
	            .body(Collections.singletonMap("error", "Invalid Credentials"));
	}

	
//	@PostMapping("/login")
//	public ResponseEntity<String> login(@RequestBody LoginRequest loginRequest ){
//		return userRepository.findByEmail(loginRequest.getEmail())
//				.filter(user -> user.getPassword().equals(loginRequest.getPassword()))
//				.map(user->ResponseEntity.ok("Login Successful"))
//				.orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Credentials"));
//	}
	
	

	
	
}

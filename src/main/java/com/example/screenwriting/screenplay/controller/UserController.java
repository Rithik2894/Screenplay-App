package com.example.screenwriting.screenplay.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.screenwriting.screenplay.entity.User;
import com.example.screenwriting.screenplay.repository.UserRepository;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/users")
public class UserController {
	
	@Autowired
	public UserRepository userRepository;
	
	@PostMapping
	public User createUser(@RequestBody User user ){
		return userRepository.save(user);
	}
	
	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
	
	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	public ResponseEntity<User> getUserById(@PathVariable Long id) {
	    return userRepository.findById(id)
	            .map(ResponseEntity::ok)
	            .orElse(ResponseEntity.notFound().build());
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<User> updateUser(@PathVariable Long id,@RequestBody User userDetails){
		
		return userRepository.findById(id)
				.map(user-> {
					user.setName(userDetails.getName());
	                user.setEmail(userDetails.getEmail());
	                User updatedUser = userRepository.save(user);
	                return ResponseEntity.ok(updatedUser);
				})
				.orElse(ResponseEntity.notFound().build());
	}
	
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Object> deleteUser(@PathVariable Long id) {
	    return userRepository.findById(id)
	            .map(user -> {
	                userRepository.delete(user);
	                return ResponseEntity.noContent().build();
	            })
	            .orElse(ResponseEntity.notFound().build());
	}
	
	  @GetMapping("/profile")
	    public ResponseEntity<String> getUserProfile() {
	        return ResponseEntity.ok("Welcome to your user profile!");
	    }




}

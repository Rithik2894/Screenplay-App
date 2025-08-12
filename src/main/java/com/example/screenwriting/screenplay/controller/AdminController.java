package com.example.screenwriting.screenplay.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api")
public class AdminController {
	
	
	@PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/dashboard")
	public String adminDashboard() {
		return "Welcome to the admin dashboard!";
	}
	
	@PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/settings")
    public String adminSettings() {
        return "Admin settings page!";
    }
	
	

}

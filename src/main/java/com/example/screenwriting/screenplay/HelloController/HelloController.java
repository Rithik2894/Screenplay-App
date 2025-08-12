package com.example.screenwriting.screenplay.HelloController;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
	
	@GetMapping("/hello")
	public String Hello() {
		return "Hello, Screenwriting World!";
	}
	
	

}
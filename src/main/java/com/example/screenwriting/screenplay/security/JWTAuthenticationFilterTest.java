//package com.example.screenwriting.screenplay.security;
//
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.http.HttpHeaders;
//import org.springframework.test.web.servlet.MockMvc;
//
//import com.example.screenwriting.screenplay.util.JwtUtil;
//
//
//@SpringBootTest
//@AutoConfigureMockMvc
//class JwtAuthenticationFilterTest {
//
//	@Autowired
//	private MockMvc mockMvc;
//
//	@Autowired
//	private JwtUtil jwtService; // To generate test JWT tokens
//
//	@Test
//	void shouldAllowAccessWithValidToken() throws Exception {
//		// Generate a valid token
//		String token = jwtService.generateToken("testuser");
//
//		// Simulate a GET request with the token in the Authorization header
//		mockMvc.perform(get("/api/users").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
//				.andExpect(status().isOk()); // Expect HTTP 200 OK
//	}
//
//	@Test
//	void shouldBlockAccessWithInvalidToken() throws Exception {
//		// Simulate a GET request with an invalid token
//		mockMvc.perform(get("/api/users").header(HttpHeaders.AUTHORIZATION, "Bearer invalidtoken"))
//				.andExpect(status().isForbidden()); // Expect HTTP 403 Forbidden
//	}
//
//	@Test
//	void shouldBlockAccessWithoutToken() throws Exception {
//		// Simulate a GET request without an Authorization header
//		mockMvc.perform(get("/api/users")).andExpect(status().isForbidden()); // Expect HTTP 403 Forbidden
//	}
//}

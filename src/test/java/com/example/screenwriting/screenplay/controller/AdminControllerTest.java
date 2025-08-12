package com.example.screenwriting.screenplay.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;


@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(SpringExtension.class)
public class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldAllowAdminAccess() throws Exception {
        // Admin access test with valid token
        mockMvc.perform(get("/admin/dashboard")
                .header(HttpHeaders.AUTHORIZATION, "Bearer validAdminToken"))
                .andExpect(status().isOk()) // Expect HTTP 200 OK
                .andExpect(content().string("Welcome to the admin dashboard!"));
    }

    @Test
    void shouldDenyAccessForNonAdmin() throws Exception {
        // Non-admin user access test with invalid token
        mockMvc.perform(get("/admin/dashboard")
                .header(HttpHeaders.AUTHORIZATION, "Bearer validUserToken"))
                .andExpect(status().isForbidden()); // Expect HTTP 403 Forbidden
    }

    @Test
    void shouldAllowUserAccess() throws Exception {
        // User access test with valid token
        mockMvc.perform(get("/user/profile")
                .header(HttpHeaders.AUTHORIZATION, "Bearer validUserToken"))
                .andExpect(status().isOk()) // Expect HTTP 200 OK
                .andExpect(content().string("Welcome to your user profile!"));
    }

    @Test
    void shouldDenyAccessForUnauthorizedUser() throws Exception {
        // Unauthorized user access test without token
        mockMvc.perform(get("/user/profile"))
                .andExpect(status().isForbidden()); // Expect HTTP 403 Forbidden
    }
}

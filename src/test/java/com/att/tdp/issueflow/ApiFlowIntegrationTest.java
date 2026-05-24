package com.att.tdp.issueflow;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ApiFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static String adminToken;

    // --- 1. USER & AUTH SCENARIOS ---

    @Test
    @Order(1)
    public void testUserRegistration() throws Exception {
        // Success
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"jdoe\", \"password\": \"pass123\", \"email\": \"j@test.com\", \"fullName\": \"John Doe\", \"role\": \"DEVELOPER\"}"))
                .andExpect(status().isOk());

        // Fail: Duplicate username/email (Assuming your system enforces unique)
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"jdoe\", \"password\": \"pass123\", \"email\": \"j@test.com\", \"fullName\": \"John Doe\", \"role\": \"DEVELOPER\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(2)
    public void testAuthentication() throws Exception {
        // Login Success
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"jdoe\", \"password\": \"pass123\"}"))
                .andExpect(status().isOk())
                .andReturn();

        // Extract token
        String content = result.getResponse().getContentAsString();
        adminToken = content.split("\"accessToken\":\"")[1].split("\"")[0];

        // Login Fail (Wrong pass)
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"jdoe\", \"password\": \"WRONG_PASS\"}"))
                .andExpect(status().isUnauthorized());
    }

    // --- 2. PROJECT SCENARIOS ---

    @Test
    @Order(3)
    public void testProjectOperations() throws Exception {
        // Success
        mockMvc.perform(post("/projects")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Project A\", \"description\": \"Desc\", \"ownerId\": 1}"))
                .andExpect(status().isOk());

        // Fail: Unauthorized (No token)
        mockMvc.perform(post("/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"NoAuth\", \"ownerId\": 1}"))
                .andExpect(status().isForbidden());
    }

    // --- 3. TICKET SCENARIOS (Edge Cases) ---

    @Test
    @Order(4)
    public void testTicketOperations() throws Exception {
        // Create Ticket Success
        mockMvc.perform(post("/tickets")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Task 1\", \"status\": \"TODO\", \"priority\": \"HIGH\", \"type\": \"FEATURE\", \"projectId\": 1}"))
                .andExpect(status().isOk());

        // Fail: Missing required field (Title)
        mockMvc.perform(post("/tickets")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"TODO\", \"projectId\": 1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(5)
    public void testTicketQueries() throws Exception {
        // Success: Get by Project
        mockMvc.perform(get("/tickets")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("projectId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))));

        // Fail: Missing Request Parameter
        mockMvc.perform(get("/tickets")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
    }

    // --- 4. ADVANCED LOGIC ---

    @Test
    @Order(6)
    public void testTicketStatusUpdate() throws Exception {
        // Update to DONE
        mockMvc.perform(patch("/tickets/1")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"DONE\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(7)
    public void testAuditLogs() throws Exception {
        // Verify logs exist after all operations above
        mockMvc.perform(get("/audit-logs")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    // --- 5. EDGE CASES & NEGATIVE TESTING ---

    @Test
    @Order(8)
    public void testTicketEdgeCases() throws Exception {
        // Fail: Create ticket with invalid priority (assuming it's an Enum)
        mockMvc.perform(post("/tickets")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Bad Ticket\", \"priority\": \"INVALID_PRIORITY\", \"projectId\": 1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(9)
    public void testUnauthorizedAccess() throws Exception {
        // Fail: Try to create a project with a random fake token
        mockMvc.perform(post("/projects")
                        .header("Authorization", "Bearer eyJhbGciOiJIUzI1NiJ9...")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Hack\", \"ownerId\": 1}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(10)
    public void testNotFoundScenarios() throws Exception {
        // Fail: Try to get a ticket that doesn't exist (ID 999)
        mockMvc.perform(get("/tickets/999")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }
}
package com.smartstore;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartstore.dto.request.LoginRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ============================================================
 *  INTEGRATION TEST — Full Spring Context + MockMvc
 * ============================================================
 *
 *  @SpringBootTest           → loads the FULL application context (all beans)
 *  @AutoConfigureMockMvc     → sets up MockMvc to test HTTP layer
 *  @ActiveProfiles("dev")    → uses application-dev.properties (H2 in-memory DB)
 *
 *  MockMvc lets you fire HTTP requests against controllers WITHOUT
 *  starting a real HTTP server (fast, in-process testing).
 *
 *  vs @WebMvcTest:
 *  - @WebMvcTest: loads ONLY the web layer (controllers + filters).
 *    External beans (services, repos) must be @MockBean'd.
 *    Faster, but less realistic.
 *  - @SpringBootTest + @AutoConfigureMockMvc: full stack, real beans.
 *    Slower, but tests the actual wiring.
 *
 *  MockMvc request builder chain:
 *    perform(get("/api/v1/products"))    → fire GET request
 *      .contentType(MediaType.APPLICATION_JSON)
 *      .header("Authorization", "Bearer " + token)
 *      .content(objectMapper.writeValueAsString(body))
 *    .andExpect(status().isOk())         → assert HTTP 200
 *    .andExpect(jsonPath("$.success").value(true))  → assert JSON field
 *    .andDo(print())                     → print request/response to console
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@DisplayName("Product API Integration Tests")
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/v1/products — should return 200 with paginated products (public endpoint)")
    void getProducts_shouldReturn200_whenPublicEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("POST /api/v1/products — should return 401 when not authenticated")
    void createProduct_shouldReturn401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Test\",\"price\":9.99,\"stockQuantity\":1,\"categoryId\":1}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register — should return 400 when invalid email")
    void register_shouldReturn400_whenInvalidEmail() throws Exception {
        String body = """
                {
                  "name": "Test User",
                  "email": "not-an-email",
                  "password": "Password1",
                  "phone": "+1234567890"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    @DisplayName("POST /api/v1/auth/login — should return 401 with wrong credentials")
    void login_shouldReturn401_whenWrongCredentials() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("nobody@example.com");
        request.setPassword("WrongPass1");

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}

package com.example.demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationTests {
    private static final String ADMIN_PASSWORD = UUID.randomUUID().toString();
    private static final String ADMIN_TOTAL = "/admin/user/total-customers";
    private static final String FAVORITES = "/customer/favorites/get-favorites/";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper mapper;

    @DynamicPropertySource
    static void adminAccount(DynamicPropertyRegistry properties) {
        properties.add("admin.username", () -> "shop-admin");
        properties.add("admin.password", () -> ADMIN_PASSWORD);
    }

    @Test
    void customerCanSignUpAndUseFavoritesWithTheirToken() throws Exception {
        String password = UUID.randomUUID().toString();
        String signup = mapper.writeValueAsString(Map.of("username", "shopper", "password", password,
                "email", "shopper@example.test", "fullName", "Demo Shopper"));
        mvc.perform(post("/signup").contentType(MediaType.APPLICATION_JSON).content(signup))
                .andExpect(status().isCreated());

        JsonNode user = login("shopper", password);
        assertThat(user.path("userRole").asText()).isEqualTo("CUSTOMER");
        int userId = user.path("userId").asInt();
        assertThat(userId).isPositive();
        String bearer = "Bearer " + user.path("token").asText();
        mvc.perform(get(FAVORITES + userId).header("Authorization", bearer)).andExpect(status().isOk());
        mvc.perform(get(ADMIN_TOTAL).header("Authorization", bearer)).andExpect(status().isForbidden());
    }

    @Test
    void configuredAdminCanAccessTheDashboardApi() throws Exception {
        JsonNode admin = login("shop-admin", ADMIN_PASSWORD);
        assertThat(admin.path("userRole").asText()).isEqualTo("ADMIN");
        String bearer = "Bearer " + admin.path("token").asText();
        mvc.perform(get(ADMIN_TOTAL).header("Authorization", bearer)).andExpect(status().isOk());
        mvc.perform(get(FAVORITES + admin.path("userId").asInt()).header("Authorization", bearer))
                .andExpect(status().isForbidden());
    }

    @Test
    void incorrectPasswordReturnsUnauthorized() throws Exception {
        String request = mapper.writeValueAsString(Map.of("username", "shop-admin", "password", "incorrect"));
        mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedRoutesRequireAValidToken() throws Exception {
        mvc.perform(get(ADMIN_TOTAL)).andExpect(status().isUnauthorized());
        mvc.perform(get(FAVORITES + 1).header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/general/products/all-products")).andExpect(status().isOk());
    }

    private JsonNode login(String username, String password) throws Exception {
        String request = mapper.writeValueAsString(Map.of("username", username, "password", password));
        String response = mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode result = mapper.readTree(response);
        assertThat(result.path("token").asText()).isNotBlank();
        return result;
    }
}

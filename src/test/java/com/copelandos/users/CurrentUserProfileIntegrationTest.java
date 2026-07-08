package com.copelandos.users;

import com.copelandos.auth.dto.ChangePasswordRequest;
import com.copelandos.auth.dto.LoginRequest;
import com.copelandos.support.PostgresTestSupport;
import com.copelandos.users.dto.UserCreateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CurrentUserProfileIntegrationTest {

    private static final String BOOTSTRAP_PASSWORD = "ChangeMeImmediately1!";
    private static final String UPDATED_PASSWORD = "NewSecurePass123!";
    private static final String MEMBER_PASSWORD = "MemberSecure123!";
    private static final String MEMBER_UPDATED_PASSWORD = "MemberUpdated123!";

    @Container
    static PostgreSQLContainer<?> postgres = PostgresTestSupport.createContainer("copelandos_current_user_test");

    @DynamicPropertySource
    static void configureDatasource(DynamicPropertyRegistry registry) {
        PostgresTestSupport.registerDatasource(postgres, registry);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @Order(1)
    void currentUserProfileIsBlockedUntilPasswordChangeIsCompleted() throws Exception {
        String token = login("chris", BOOTSTRAP_PASSWORD);

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", is("Password change required before accessing this resource")));
    }

    @Test
    @Order(2)
    void unauthenticatedRequestToCurrentUserProfileIsRejected() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(3)
    void authenticatedUserCanRetrieveOwnProfileViaMeEndpoint() throws Exception {
        String token = completePasswordChange("chris", BOOTSTRAP_PASSWORD, UPDATED_PASSWORD);

        MvcResult result = mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username", is("chris")))
                .andExpect(jsonPath("$.data.email").exists())
                .andExpect(jsonPath("$.data.displayName").exists())
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.password").doesNotExist())
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist())
                .andReturn();

        String userId = objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data")
                .path("id")
                .asText();

        mockMvc.perform(get("/api/users/" + userId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username", is("chris")));
    }

    @Test
    @Order(4)
    void currentUserProfileAlwaysReflectsAuthenticatedPrincipal() throws Exception {
        String ownerToken = login("chris", UPDATED_PASSWORD);

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserCreateRequest(
                                "member1",
                                "member1@copelandos.local",
                                "Member One",
                                MEMBER_PASSWORD,
                                Set.of("MEMBER"),
                                true
                        ))))
                .andExpect(status().isCreated());

        String memberToken = login("member1", MEMBER_PASSWORD);

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + memberToken))
                .andExpect(status().isForbidden());

        memberToken = completePasswordChange("member1", MEMBER_PASSWORD, MEMBER_UPDATED_PASSWORD);

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + memberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username", is("member1")))
                .andExpect(jsonPath("$.data.username", not("chris")));

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username", is("chris")))
                .andExpect(jsonPath("$.data.username", not("member1")));
    }

    @Test
    @Order(5)
    void getUserByIdStillAcceptsUuidIdentifiers() throws Exception {
        String token = login("chris", UPDATED_PASSWORD);

        MvcResult me = mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        String userId = objectMapper.readTree(me.getResponse().getContentAsString())
                .path("data")
                .path("id")
                .asText();

        UUID.fromString(userId);

        mockMvc.perform(get("/api/users/" + userId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id", is(userId)));
    }

    @Test
    @Order(6)
    void getUserByIdWithNonUuidValueReturnsBadRequest() throws Exception {
        String token = login("chris", UPDATED_PASSWORD);

        mockMvc.perform(get("/api/users/CJcrispy")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", is("Invalid UUID format")))
                .andExpect(jsonPath("$.path", is("/api/users/CJcrispy")));
    }

    private String login(String username, String password) throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(username, password))))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(login.getResponse().getContentAsString()).get("accessToken").asText();
    }

    private String completePasswordChange(
            String username,
            String currentPassword,
            String newPassword
    ) throws Exception {
        String token = login(username, currentPassword);

        mockMvc.perform(post("/api/auth/change-password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ChangePasswordRequest(currentPassword, newPassword))))
                .andExpect(status().isOk());

        return login(username, newPassword);
    }
}

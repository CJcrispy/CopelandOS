package com.copelandos.colognes;

import com.copelandos.security.UserPrincipal;
import com.copelandos.support.PostgresTestSupport;
import com.copelandos.users.entity.Role;
import com.copelandos.users.entity.User;
import com.copelandos.users.repository.RoleRepository;
import com.copelandos.users.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
@Transactional
class CologneIntegrationTest {

    private static final String COLOGNES = "/api/colognes";

    @Container
    static PostgreSQLContainer<?> postgres = PostgresTestSupport.createContainer("copelandos_cologne_test");

    @DynamicPropertySource
    static void configureDatasource(DynamicPropertyRegistry registry) {
        PostgresTestSupport.registerDatasource(postgres, registry);
    }

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private EntityManager entityManager;

    private RequestPostProcessor parent;
    private RequestPostProcessor child;

    @BeforeEach
    void createUsers() {
        parent = user(UserPrincipal.from(createUser("parent")));
        child = user(UserPrincipal.from(createUser("child")));
    }

    @Test
    void savesReplacesAndDeletesABottle() throws Exception {
        String url = create(Map.of("name", "Night Cedar", "house", "Example House", "color", "#c98a3d",
                "topNotes", "Bergamot", "seasons", List.of("WINTER", "FALL"), "sizeMl", 100,
                "remainingPercent", 60, "rating", 4));
        list(parent)
                .andExpect(jsonPath("$.data[0].house", is("Example House")))
                .andExpect(jsonPath("$.data[0].seasons", contains("FALL", "WINTER")))
                .andExpect(jsonPath("$.data[0].remainingPercent", is(60)))
                .andExpect(jsonPath("$.data[0].visibility", is("PRIVATE")));

        mockMvc.perform(json(put(url), Map.of("name", "Night Cedar", "color", "#112233", "remainingPercent", 5,
                        "seasons", List.of("FALL"))).with(parent))
                .andExpect(status().isOk());
        list(parent)
                .andExpect(jsonPath("$.data[0].house", nullValue()))
                .andExpect(jsonPath("$.data[0].seasons", contains("FALL")))
                .andExpect(jsonPath("$.data[0].rating", nullValue()));

        mockMvc.perform(delete(url).with(parent)).andExpect(status().isNoContent());
        list(parent).andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    void bottlesAreOnlyShownToAndChangedByTheRightPeople() throws Exception {
        create(Map.of("name", "Hidden", "color", "#c98a3d", "remainingPercent", 100));
        String url = create(Map.of("name", "Shared", "color", "#c98a3d", "remainingPercent", 100, "visibility", "FAMILY"));

        list(child).andExpect(jsonPath("$.data[*].name", contains("Shared")));
        mockMvc.perform(get(COLOGNES)).andExpect(status().isOk()).andExpect(jsonPath("$.data", hasSize(0)));
        mockMvc.perform(json(put(url), Map.of("name", "Mine", "color", "#c98a3d", "remainingPercent", 1)).with(child))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete(url).with(child)).andExpect(status().isForbidden());
        mockMvc.perform(json(post(COLOGNES), Map.of("name", "X", "color", "#c98a3d", "remainingPercent", 1)))
                .andExpect(status().isUnauthorized());
    }

    private String create(Map<String, ?> cologne) throws Exception {
        String body = mockMvc.perform(json(post(COLOGNES), cologne).with(parent))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return COLOGNES + "/" + JsonPath.read(body, "$.data.id");
    }

    /** Reads from the database rather than from what the request left in memory. */
    private ResultActions list(RequestPostProcessor caller) throws Exception {
        entityManager.flush();
        entityManager.clear();
        return mockMvc.perform(get(COLOGNES).with(caller)).andExpect(status().isOk());
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, Object body) throws Exception {
        return request.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
    }

    private User createUser(String username) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@copelandos.local");
        user.setDisplayName(username);
        user.setPasswordHash("unused");
        user.setEnabled(true);
        user.setMustChangePassword(false);
        user.setRoles(Set.of(roleRepository.findByName(Role.MEMBER).orElseThrow()));
        return userRepository.saveAndFlush(user);
    }
}

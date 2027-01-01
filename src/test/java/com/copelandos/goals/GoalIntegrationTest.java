package com.copelandos.goals;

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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
@Transactional
class GoalIntegrationTest {

    private static final String GOALS = "/api/goals";

    @Container
    static PostgreSQLContainer<?> postgres = PostgresTestSupport.createContainer("copelandos_goal_test");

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
    private RequestPostProcessor owner;

    @BeforeEach
    void createUsers() {
        parent = user(UserPrincipal.from(createUser("parent", Role.MEMBER)));
        owner = user(UserPrincipal.from(createUser("boss", Role.OWNER)));
    }

    @Test
    void addingGoalsKeepsTheOnesOnTheCardInPlace() throws Exception {
        create(2027, "Run a race", "Read 12 books");
        List<Integer> before = squares(2027);

        create(2027, "Learn to swim");

        List<Integer> after = squares(2027);
        assertThat(after.subList(0, 2)).isEqualTo(before);
        assertThat(after).doesNotHaveDuplicates().doesNotContain(12).doesNotContainNull();
        assertThat(squares(2026)).isEmpty();
    }

    @Test
    void shufflingDealsAValidCardThatKeepsFinishedGoals() throws Exception {
        create(2027, IntStream.range(0, 30).mapToObj(i -> "Goal " + i).toArray(String[]::new));
        List<String> ids = read(2027, "$.data[*].id");
        String waiting = ids.get(squares(2027).indexOf(null));
        mockMvc.perform(json(put(GOALS + "/" + waiting), Map.of("title", "Done one", "done", true)).with(parent))
                .andExpect(status().isOk());

        mockMvc.perform(post(GOALS + "/shuffle?year=2027").with(parent)).andExpect(status().isOk());

        List<Integer> squares = squares(2027);
        assertThat(squares.stream().filter(Objects::nonNull).toList())
                .hasSize(24).doesNotHaveDuplicates().doesNotContain(12);
        assertThat(squares.get(ids.indexOf(waiting))).isNotNull();
        // The constraint is deferred and this test never commits, so check it now.
        entityManager.createNativeQuery("SET CONSTRAINTS ALL IMMEDIATE").executeUpdate();
    }

    @Test
    void goalsBelongToOnePersonOnly() throws Exception {
        create(2027, "Secret");
        String url = GOALS + "/" + this.<List<String>>read(2027, "$.data[*].id").get(0);

        String seen = mockMvc.perform(get(GOALS + "?year=2027").with(owner))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(JsonPath.<List<?>>read(seen, "$.data")).isEmpty();
        mockMvc.perform(json(put(url), Map.of("title", "X", "done", true)).with(owner)).andExpect(status().isNotFound());
        mockMvc.perform(delete(url).with(owner)).andExpect(status().isNotFound());
        mockMvc.perform(get(GOALS + "?year=2027")).andExpect(status().isUnauthorized());

        mockMvc.perform(delete(url).with(parent)).andExpect(status().isNoContent());
        assertThat(squares(2027)).isEmpty();
    }

    @Test
    void rejectsBlankGoals() throws Exception {
        mockMvc.perform(json(post(GOALS), Map.of("year", 2027, "titles", List.of("Fine", " "))).with(parent))
                .andExpect(status().isBadRequest());
    }

    private void create(int year, String... titles) throws Exception {
        mockMvc.perform(json(post(GOALS), Map.of("year", year, "titles", Arrays.asList(titles))).with(parent))
                .andExpect(status().isCreated());
    }

    private List<Integer> squares(int year) throws Exception {
        return read(year, "$.data[*].square");
    }

    /** Reads from the database rather than from what the request left in memory. */
    private <T> T read(int year, String path) throws Exception {
        entityManager.flush();
        entityManager.clear();
        String body = mockMvc.perform(get(GOALS + "?year=" + year).with(parent))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, path);
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, Object body) throws Exception {
        return request.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
    }

    private User createUser(String username, String role) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@copelandos.local");
        user.setDisplayName(username);
        user.setPasswordHash("unused");
        user.setEnabled(true);
        user.setMustChangePassword(false);
        user.setRoles(Set.of(roleRepository.findByName(role).orElseThrow()));
        return userRepository.saveAndFlush(user);
    }
}

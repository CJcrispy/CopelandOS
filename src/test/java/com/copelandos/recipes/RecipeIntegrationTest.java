package com.copelandos.recipes;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
@Transactional
class RecipeIntegrationTest {

    private static final String RECIPES = "/api/recipes";
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1, 2};

    @Container
    static PostgreSQLContainer<?> postgres = PostgresTestSupport.createContainer("copelandos_recipe_test");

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
    void savesAWholeRecipeInOrder() throws Exception {
        String url = create(Map.of(
                "title", "Iced buns",
                "imageUrl", "https://food.example/buns.jpg",
                "sourceUrl", "https://food.example/buns",
                "categories", List.of("DESSERT"),
                "ingredients", List.of(
                        Map.of("ingredientName", "Butter", "quantity", "50", "unit", "g"),
                        Map.of("ingredientName", "Salt"),
                        Map.of("ingredientName", "butter", "quantity", "1", "unit", "tbsp")),
                "steps", List.of("Mix.", "Bake.", "Ice.")));

        read(url)
                .andExpect(jsonPath("$.data.visibility", is("PRIVATE")))
                .andExpect(jsonPath("$.data.imageUrl", is("https://food.example/buns.jpg")))
                .andExpect(jsonPath("$.data.categories", contains("DESSERT")))
                .andExpect(jsonPath("$.data.ingredients[*].ingredientName", contains("Butter", "Salt", "Butter")))
                .andExpect(jsonPath("$.data.ingredients[1].quantity", nullValue()))
                .andExpect(jsonPath("$.data.steps[*].instruction", contains("Mix.", "Bake.", "Ice.")));
    }

    @Test
    void replacingClearsWhatIsLeftOut() throws Exception {
        String url = create(Map.of("title", "Soup", "servings", 4, "categories", List.of("LUNCH"),
                "ingredients", List.of(Map.of("ingredientName", "Leek")), "steps", List.of("Chop.", "Boil.")));

        mockMvc.perform(json(put(url), Map.of("title", "Stew", "steps", List.of("Boil.", "Chop."))).with(parent))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.steps[*].stepNumber", contains(1, 2)));

        read(url)
                .andExpect(jsonPath("$.data.title", is("Stew")))
                .andExpect(jsonPath("$.data.servings", nullValue()))
                .andExpect(jsonPath("$.data.categories", hasSize(0)))
                .andExpect(jsonPath("$.data.ingredients", hasSize(0)))
                .andExpect(jsonPath("$.data.steps[*].instruction", contains("Boil.", "Chop.")));
    }

    @Test
    void onlyTheOwnerCanReplaceARecipe() throws Exception {
        String url = create(Map.of("title", "Soup", "visibility", "FAMILY"));
        mockMvc.perform(json(put(url), Map.of("title", "Mine")).with(child)).andExpect(status().isForbidden());
    }

    @Test
    void linksMustBeWebAddresses() throws Exception {
        for (String field : List.of("imageUrl", "sourceUrl")) {
            mockMvc.perform(json(post(RECIPES), Map.of("title", "Soup", field, "javascript:alert(1)")).with(parent))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void importingNeedsALogin() throws Exception {
        mockMvc.perform(json(post(RECIPES + "/import"), Map.of("url", "https://food.example/")))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(json(post(RECIPES + "/import"), Map.of("url", "http://127.0.0.1/")).with(parent))
                .andExpect(status().isBadRequest());
    }

    @Test
    void photosCanBeUploadedAndOpened() throws Exception {
        String body = mockMvc.perform(post("/api/photos").contentType(MediaType.IMAGE_JPEG).content(JPEG).with(parent))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get(JsonPath.<String>read(body, "$.data.url")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(content().bytes(JPEG));
    }

    @Test
    void onlyJpegPhotosFromSignedInUsersAreAccepted() throws Exception {
        mockMvc.perform(post("/api/photos").contentType(MediaType.IMAGE_JPEG).content(JPEG))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/photos").contentType(MediaType.IMAGE_JPEG).content("<svg>").with(parent))
                .andExpect(status().isBadRequest());
    }

    private String create(Map<String, ?> recipe) throws Exception {
        String body = mockMvc.perform(json(post(RECIPES), recipe).with(parent))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return RECIPES + "/" + JsonPath.read(body, "$.data.id");
    }

    /** Reads from the database rather than from what the request left in memory. */
    private ResultActions read(String url) throws Exception {
        entityManager.flush();
        entityManager.clear();
        return mockMvc.perform(get(url).with(parent)).andExpect(status().isOk());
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

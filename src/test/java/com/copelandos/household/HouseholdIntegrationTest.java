package com.copelandos.household;

import com.copelandos.books.entity.Book;
import com.copelandos.books.entity.BookGenre;
import com.copelandos.books.entity.ReadingStatus;
import com.copelandos.books.repository.BookRepository;
import com.copelandos.common.enums.Visibility;
import com.copelandos.security.UserPrincipal;
import com.copelandos.support.PostgresTestSupport;
import com.copelandos.users.entity.Role;
import com.copelandos.users.entity.User;
import com.copelandos.users.repository.RoleRepository;
import com.copelandos.users.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.util.Map;
import java.util.Set;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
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
class HouseholdIntegrationTest {

    private static final String PEOPLE = "/api/household/people";
    private static final String CONTACTS = "/api/household/contacts";

    @Container
    static PostgreSQLContainer<?> postgres = PostgresTestSupport.createContainer("copelandos_household_test");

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
    private BookRepository bookRepository;
    @Autowired
    private EntityManager entityManager;

    private User parentUser;
    private RequestPostProcessor parent;
    private RequestPostProcessor child;
    private RequestPostProcessor guest;

    @BeforeEach
    void createUsers() {
        parentUser = createUser("parent", Role.MEMBER);
        parent = user(UserPrincipal.from(parentUser));
        child = user(UserPrincipal.from(createUser("child", Role.MEMBER)));
        guest = user(UserPrincipal.from(createUser("visitor", Role.GUEST)));
    }

    @Test
    void householdDataNeedsALogin() throws Exception {
        mockMvc.perform(get(PEOPLE)).andExpect(status().isUnauthorized());
        mockMvc.perform(get(CONTACTS)).andExpect(status().isUnauthorized());
    }

    @Test
    void familyRecordsAreSharedWithMembersAndPrivateOnesAreNot() throws Exception {
        create(PEOPLE, parent, Map.of("name", "Shared"));
        create(PEOPLE, parent, Map.of("name", "Hidden", "visibility", "PRIVATE"));

        mockMvc.perform(get(PEOPLE).with(child)).andExpect(jsonPath("$.data[*].name", contains("Shared")));
        mockMvc.perform(get(PEOPLE).with(parent)).andExpect(jsonPath("$.data[*].name", contains("Hidden", "Shared")));
        mockMvc.perform(get(PEOPLE).with(guest)).andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    void familySharingAlsoAppliesToExistingCollections() throws Exception {
        Book book = new Book();
        book.setTitle("Family book");
        book.setGenre(BookGenre.OTHER);
        book.setReadingStatus(ReadingStatus.WANT_TO_READ);
        book.setVisibility(Visibility.FAMILY);
        book.setOwner(parentUser);
        String url = "/api/books/" + bookRepository.saveAndFlush(book).getId();

        mockMvc.perform(get(url).with(child)).andExpect(status().isOk());
        mockMvc.perform(get("/api/books").with(child))
                .andExpect(jsonPath("$.data.content[*].title", hasItem("Family book")));
        mockMvc.perform(get(url).with(guest)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[*].title", not(hasItem("Family book"))));
    }

    @Test
    void sharedRecordsCanOnlyBeChangedByTheirOwner() throws Exception {
        String person = PEOPLE + "/" + create(PEOPLE, parent, Map.of("name", "Shared"));
        String contact = CONTACTS + "/" + create(CONTACTS, parent, Map.of("name", "Clinic", "category", "DOCTOR"));

        mockMvc.perform(json(put(person), Map.of("name", "Changed")).with(child)).andExpect(status().isForbidden());
        mockMvc.perform(delete(person).with(child)).andExpect(status().isForbidden());
        mockMvc.perform(json(put(contact), Map.of("name", "Changed", "category", "DOCTOR")).with(child))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete(contact).with(child)).andExpect(status().isForbidden());
    }

    @Test
    void publicVisibilityIsRejected() throws Exception {
        mockMvc.perform(json(post(PEOPLE), Map.of("name", "A", "visibility", "PUBLIC")).with(parent))
                .andExpect(status().isBadRequest());
        mockMvc.perform(json(post(CONTACTS), Map.of("name", "A", "category", "OTHER", "visibility", "PUBLIC"))
                        .with(parent))
                .andExpect(status().isBadRequest());
    }

    @Test
    void contactCannotBeLinkedToAPersonTheCallerCannotSee() throws Exception {
        String hidden = create(PEOPLE, parent, Map.of("name", "Hidden", "visibility", "PRIVATE"));

        mockMvc.perform(json(post(CONTACTS), Map.of("name", "A", "category", "OTHER", "personId", hidden)).with(child))
                .andExpect(status().isForbidden());
    }

    @Test
    void replacingAContactClearsBlankAndOmittedFields() throws Exception {
        String person = create(PEOPLE, parent, Map.of("name", "Kid"));
        String url = CONTACTS + "/" + create(CONTACTS, parent, Map.of(
                "name", "Office", "category", "SCHOOL", "phone", "555-0100", "email", "a@b.test", "personId", person));

        mockMvc.perform(json(put(url), Map.of("name", "Office", "category", "SCHOOL", "email", "")).with(parent))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.phone", nullValue()))
                .andExpect(jsonPath("$.data.email", nullValue()))
                .andExpect(jsonPath("$.data.personId", nullValue()));
    }

    @Test
    void deletingAPersonKeepsTheirContacts() throws Exception {
        String person = create(PEOPLE, parent, Map.of("name", "Kid"));
        create(CONTACTS, parent, Map.of("name", "Clinic", "category", "DOCTOR", "personId", person));

        mockMvc.perform(delete(PEOPLE + "/" + person).with(parent)).andExpect(status().isNoContent());
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get(CONTACTS).with(parent))
                .andExpect(jsonPath("$.data[0].name", is("Clinic")))
                .andExpect(jsonPath("$.data[0].personId", nullValue()));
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

    private String create(String url, RequestPostProcessor as, Map<String, ?> body) throws Exception {
        String response = mockMvc.perform(json(post(url), body).with(as))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).path("data").path("id").asText();
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, Map<String, ?> body)
            throws Exception {
        return request.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
    }
}

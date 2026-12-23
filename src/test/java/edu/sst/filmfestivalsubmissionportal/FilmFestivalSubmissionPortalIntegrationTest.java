package edu.sst.filmfestivalsubmissionportal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:lab03tests;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class FilmFestivalSubmissionPortalIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired FilmEntryRepository entries;
    @Autowired FilmmakerProfileRepository profiles;

    @BeforeEach
    void clearTestDatabase() {
        entries.deleteAll();
        profiles.deleteAll();
    }

    @Test
    void lab02WorkflowAndDtoMapping() throws Exception {
        long owner = profile("Mira Sen", "mira@example.test");
        long entry = listing("Night Market", owner);
        mvc.perform(get("/api/profiles/{id}", owner)).andExpect(status().isOk())
                .andExpect(jsonPath("$.*", hasSize(5))).andExpect(jsonPath("$.name").value("Mira Sen"));
        mvc.perform(get("/api/listings/{id}", entry)).andExpect(status().isOk())
                .andExpect(jsonPath("$.*", hasSize(5))).andExpect(jsonPath("$.ownerId").value(owner));
        mvc.perform(put("/api/profiles/{id}", owner).contentType(MediaType.APPLICATION_JSON)
                .content(body("name", "Mira Updated", "email", "MIRA@example.test", "bio", "Updated biography", "tags", List.of("drama"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(owner));
        mvc.perform(patch("/api/profiles/{id}", owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"  Mira Revised  \"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Mira Revised"))
                .andExpect(jsonPath("$.bio").value("Updated biography")).andExpect(jsonPath("$.tags[0]").value("drama"));
        mvc.perform(put("/api/listings/{id}", entry).contentType(MediaType.APPLICATION_JSON)
                .content(body("title", "Market Film", "synopsis", "Replacement synopsis", "tags", List.of("feature"), "ownerId", owner)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(entry));
        mvc.perform(patch("/api/listings/{id}", entry).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"  Revised Film  \"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Revised Film"))
                .andExpect(jsonPath("$.synopsis").value("Replacement synopsis"))
                .andExpect(jsonPath("$.tags[0]").value("feature")).andExpect(jsonPath("$.ownerId").value(owner));
        mvc.perform(patch("/api/listings/{id}", entry).contentType(MediaType.APPLICATION_JSON).content("{\"tags\":[]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tags", hasSize(0)));
        mvc.perform(patch("/api/profiles/{id}", owner).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Mira Revised"));
        mvc.perform(patch("/api/listings/{id}", entry).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Revised Film"));
    }

    static Stream<Arguments> invalidCreates() {
        String longEmail = "a".repeat(245) + "@example.test";
        return Stream.of(
                Arguments.of("/api/profiles", "{\"name\":\"  \",\"email\":\"a@example.test\",\"bio\":\"Valid biography\",\"tags\":[]}"),
                Arguments.of("/api/profiles", "{\"name\":\" a \",\"email\":\"a@example.test\",\"bio\":\"Valid biography\",\"tags\":[]}"),
                Arguments.of("/api/profiles", "{\"name\":\"" + "a".repeat(101) + "\",\"email\":\"a@example.test\",\"bio\":\"Valid biography\",\"tags\":[]}"),
                Arguments.of("/api/profiles", "{\"name\":\"Name\",\"email\":\"bad\",\"bio\":\"Valid biography\",\"tags\":[]}"),
                Arguments.of("/api/profiles", "{\"name\":\"Name\",\"email\":\"" + longEmail + "\",\"bio\":\"Valid biography\",\"tags\":[]}"),
                Arguments.of("/api/profiles", "{\"name\":\"Name\",\"email\":\"a@example.test\",\"bio\":\"  \",\"tags\":[]}"),
                Arguments.of("/api/profiles", "{\"name\":\"Name\",\"email\":\"a@example.test\",\"bio\":\" 1234 \",\"tags\":[]}"),
                Arguments.of("/api/profiles", "{\"name\":\"Name\",\"email\":\"a@example.test\",\"bio\":\"" + "x".repeat(1001) + "\",\"tags\":[]}"),
                Arguments.of("/api/profiles", "{\"name\":\"Name\",\"email\":\"a@example.test\",\"bio\":\"Valid biography\",\"tags\":[" + "\"tag\",".repeat(10) + "\"last\"]}"),
                Arguments.of("/api/profiles", "{\"name\":\"Name\",\"email\":\"a@example.test\",\"bio\":\"Valid biography\",\"tags\":[\"  \"]}"),
                Arguments.of("/api/profiles", "{\"name\":\"Name\",\"email\":\"a@example.test\",\"bio\":\"Valid biography\",\"tags\":[\"" + "x".repeat(41) + "\"]}"),
                Arguments.of("/api/profiles", "{\"name\":\"Name\",\"email\":\"a@example.test\",\"bio\":\"Valid biography\"}"),
                Arguments.of("/api/listings", "{\"title\":\"x\",\"synopsis\":\"Valid synopsis\",\"tags\":[],\"ownerId\":1}"),
                Arguments.of("/api/listings", "{\"title\":\"Title\",\"synopsis\":\"  \",\"tags\":[],\"ownerId\":1}"),
                Arguments.of("/api/listings", "{\"title\":\"Title\",\"synopsis\":\"Valid synopsis\",\"tags\":[]}"),
                Arguments.of("/api/listings", "{\"title\":\"Title\",\"synopsis\":\"Valid synopsis\",\"tags\":[],\"ownerId\":0}"),
                Arguments.of("/api/listings", "{\"title\":\"Title\",\"synopsis\":\"Valid synopsis\",\"tags\":[],\"ownerId\":-1}"),
                Arguments.of("/api/listings", "{\"title\":\"" + "x".repeat(101) + "\",\"synopsis\":\"Valid synopsis\",\"tags\":[],\"ownerId\":1}"),
                Arguments.of("/api/listings", "{\"title\":\"Title\",\"synopsis\":\"1234\",\"tags\":[],\"ownerId\":1}"),
                Arguments.of("/api/listings", "{\"title\":\"Title\",\"synopsis\":\"" + "x".repeat(1001) + "\",\"tags\":[],\"ownerId\":1}"),
                Arguments.of("/api/listings", "{\"title\":\"Title\",\"synopsis\":\"Valid synopsis\",\"tags\":[\" " + "x".repeat(41) + " \"],\"ownerId\":1}"),
                Arguments.of("/api/listings", "{\"title\":\"Title\",\"synopsis\":\"Valid synopsis\",\"tags\":[],\"ownerId\":1.5}"),
                Arguments.of("/api/listings", "{\"title\":\"Title\",\"synopsis\":\"Valid synopsis\",\"tags\":[],\"ownerId\":\"1\"}"),
                Arguments.of("/api/listings", "{\"title\":42,\"synopsis\":\"Valid synopsis\",\"tags\":[],\"ownerId\":1}"),
                Arguments.of("/api/listings", "{\"title\":\"Title\",\"synopsis\":\"Valid synopsis\",\"tags\":[null],\"ownerId\":1}"),
                Arguments.of("/api/profiles", "{")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidCreates")
    void invalidCreateReturnsStructured400(String route, String payload) throws Exception {
        mvc.perform(post(route).contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value(route)).andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.errors").isMap()).andExpect(jsonPath("$.*", hasSize(4)));
        assertEquals(0, profiles.count());
        assertEquals(0, entries.count());
    }

    @Test
    void invalidUpdatesAndDuplicatesLeaveDataUnchanged() throws Exception {
        long owner = profile("Mira Sen", "mira@example.test");
        profile("Other Person", "other@example.test");
        long entry = listing("Night Market", owner);
        for (String payload : List.of("{\"name\":null}", "{\"email\":null}", "{\"bio\":null}",
                "{\"tags\":null}", "{\"name\":\"x\"}", "{\"bio\":\"bad\"}", "{\"tags\":[\" \" ]}")) {
            mvc.perform(patch("/api/profiles/{id}", owner).contentType(MediaType.APPLICATION_JSON).content(payload))
                    .andExpect(status().isBadRequest());
        }
        for (String payload : List.of("{\"title\":null}", "{\"synopsis\":null}", "{\"tags\":null}",
                "{\"ownerId\":null}", "{\"ownerId\":0}", "{\"title\":\"x\"}")) {
            mvc.perform(patch("/api/listings/{id}", entry).contentType(MediaType.APPLICATION_JSON).content(payload))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(put("/api/profiles/{id}", owner).contentType(MediaType.APPLICATION_JSON)
                .content(body("name", "Changed", "email", "OTHER@example.test", "bio", "Valid biography", "tags", List.of())))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.errors", anEmptyMap()));
        mvc.perform(patch("/api/profiles/{id}", owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Changed\",\"email\":\"OTHER@example.test\"}"))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/listings/{id}", entry).contentType(MediaType.APPLICATION_JSON)
                .content(body("title", "Changed", "synopsis", "Valid synopsis", "tags", List.of(), "ownerId", 999999)))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/profiles/{id}", owner).contentType(MediaType.APPLICATION_JSON)
                .content(body("name", "Changed", "email", "mira@example.test", "bio", "bad", "tags", List.of())))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.bio").exists());
        mvc.perform(put("/api/listings/{id}", entry).contentType(MediaType.APPLICATION_JSON)
                .content(body("title", "X", "synopsis", "Valid synopsis", "tags", List.of(), "ownerId", owner)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.title").exists());
        mvc.perform(get("/api/profiles/{id}", owner)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mira Sen")).andExpect(jsonPath("$.email").value("mira@example.test"));
        mvc.perform(get("/api/listings/{id}", entry)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Night Market")).andExpect(jsonPath("$.ownerId").value(owner));
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
                .content(body("name", "Duplicate", "email", "MIRA@example.test", "bio", "Valid biography", "tags", List.of())))
                .andExpect(status().isConflict());
        assertThrows(DataIntegrityViolationException.class, () -> profiles.saveAndFlush(
                new FilmmakerProfile("Duplicate", "mira@example.test", "Valid biography", Set.of())));
    }

    @Test
    void paginationAcrossAllCollectionRoutes() throws Exception {
        long owner = profile("First Person", "first@example.test");
        profile("Second Person", "second@example.test");
        long other = profile("Third Person", "third@example.test");
        listing("First Film", owner);
        listing("Second Film", owner);
        listing("Third Film", owner);
        listing("Other Film", other);
        List<String> routes = List.of("/api/profiles", "/api/profiles/search", "/api/listings",
                "/api/listings/search", "/api/listings/by-owner/" + owner);
        int[] counts = {3, 3, 4, 4, 3};
        for (int i = 0; i < routes.size(); i++) {
            String route = routes.get(i);
            int count = counts[i];
            mvc.perform(collection(route)).andExpect(status().isOk()).andExpect(jsonPath("$.page").value(0))
                    .andExpect(jsonPath("$.size").value(10)).andExpect(jsonPath("$.totalElements").value(count))
                    .andExpect(jsonPath("$.totalPages").value(1)).andExpect(jsonPath("$.first").value(true))
                    .andExpect(jsonPath("$.last").value(true)).andExpect(jsonPath("$.content", hasSize(count)));
            long previous = -1;
            for (int page = 0; page < count; page++) {
                var result = mvc.perform(collection(route).param("page", "" + page).param("size", "1"))
                        .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(count))
                        .andExpect(jsonPath("$.totalPages").value(count)).andExpect(jsonPath("$.first").value(page == 0))
                        .andExpect(jsonPath("$.last").value(page == count - 1)).andExpect(jsonPath("$.content", hasSize(1)))
                        .andReturn();
                long id = json.readTree(result.getResponse().getContentAsString()).at("/content/0/id").asLong();
                assertTrue(id > previous);
                previous = id;
            }
            mvc.perform(collection(route).param("page", "0").param("size", "100"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.size").value(100));
            mvc.perform(collection(route).param("page", "9").param("size", "2"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(0)))
                    .andExpect(jsonPath("$.totalElements").value(count)).andExpect(jsonPath("$.totalPages").value((count + 1) / 2))
                    .andExpect(jsonPath("$.first").value(false)).andExpect(jsonPath("$.last").value(true));
            mvc.perform(collection(route).param("page", "2147483647").param("size", "100"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(0)))
                    .andExpect(jsonPath("$.totalElements").value(count)).andExpect(jsonPath("$.last").value(true));
            for (String[] invalid : List.of(new String[]{"page","-1"}, new String[]{"size","0"},
                    new String[]{"size","101"}, new String[]{"size","-1"}, new String[]{"page","abc"},
                    new String[]{"page",""}, new String[]{"size",""}, new String[]{"page","2147483648"})) {
                mvc.perform(collection(route).param(invalid[0], invalid[1])).andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.errors").isMap());
            }
        }
    }

    @Test
    void emptyResultsAndExactDistinctSearch() throws Exception {
        for (String route : List.of("/api/profiles", "/api/profiles/search", "/api/listings", "/api/listings/search")) {
            mvc.perform(collection(route).param("page", "2")).andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(0))).andExpect(jsonPath("$.totalElements").value(0))
                    .andExpect(jsonPath("$.totalPages").value(0)).andExpect(jsonPath("$.first").value(true))
                    .andExpect(jsonPath("$.last").value(true));
        }
        long owner = profile("First Person", "first@example.test");
        mvc.perform(get("/api/listings/by-owner/{id}", owner)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0))).andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true)).andExpect(jsonPath("$.totalPages").value(0));
        listing("First Film", owner);
        for (String route : List.of("/api/profiles/search", "/api/listings/search")) {
            mvc.perform(get(route).param("tag", "comm")).andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalElements").value(0));
            mvc.perform(get(route).param("tag", "  CoMmOn  ")).andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalElements").value(1)).andExpect(jsonPath("$.content", hasSize(1)));
            mvc.perform(get(route)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.tag").exists());
            mvc.perform(get(route).param("tag", "  ")).andExpect(status().isBadRequest());
            mvc.perform(get(route).param("tag", "x".repeat(41))).andExpect(status().isBadRequest());
        }
    }

    @Test
    void missingResourcesInvalidIdsAndFrameworkStatuses() throws Exception {
        mvc.perform(get("/api/profiles/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/by-owner/999999")).andExpect(status().isNotFound());
        for (String route : List.of("/api/profiles/0", "/api/listings/-1", "/api/listings/by-owner/0", "/api/profiles/abc")) {
            mvc.perform(get(route)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.path").value(route));
        }
        mvc.perform(delete("/api/profiles")).andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
        mvc.perform(post("/api/profiles").contentType(MediaType.TEXT_PLAIN).content("text"))
                .andExpect(status().isUnsupportedMediaType()).andExpect(jsonPath("$.status").value(415));
        mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
                .content(body("title", "Title", "synopsis", "Valid synopsis", "tags", List.of(), "ownerId", 999999)))
                .andExpect(status().isNotFound());
    }

    private MockHttpServletRequestBuilder collection(String route) {
        var request = get(route);
        if (route.endsWith("/search")) request.param("tag", "COMMON");
        return request;
    }

    private long profile(String name, String email) throws Exception {
        var result = mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
                .content(body("name", name, "email", email, "bio", "Independent filmmaker", "tags", List.of("common", "Common"))))
                .andExpect(status().isCreated()).andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private long listing(String title, long owner) throws Exception {
        var result = mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
                .content(body("title", title, "synopsis", "An evening market documentary", "tags", List.of("common", "Common"), "ownerId", owner)))
                .andExpect(status().isCreated()).andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private String body(Object... pairs) throws Exception {
        Map<String, Object> values = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) values.put((String) pairs[i], pairs[i + 1]);
        return json.writeValueAsString(values);
    }
}

package edu.sst.filmfestivalsubmissionportal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:lab02tests;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class FilmFestivalSubmissionPortalIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private FilmEntryRepository entries;
    @Autowired private FilmmakerProfileRepository profiles;

    @BeforeEach
    void clearDatabase() {
        entries.deleteAll();
        profiles.deleteAll();
    }

    @Test
    void sampleScenarioIsCreatedListedRetrievedAndSearchable() throws Exception {
        long profileId = createProfile("Mira Sen", "mira@example.test", "Independent documentary filmmaker", "documentary");
        long entryId = createEntry("Night Market", "Short documentary about an evening market", profileId, "short-film");

        mvc.perform(get("/api/profiles")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/profiles/{id}", profileId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mira Sen"))
                .andExpect(jsonPath("$.*", hasSize(5)));
        mvc.perform(get("/api/listings")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/listings/{id}", entryId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerId").value(profileId))
                .andExpect(jsonPath("$.*", hasSize(5)));
        mvc.perform(get("/api/profiles/search").param("tag", "DoCuMeNtArY"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Mira Sen"));
        mvc.perform(get("/api/listings/search").param("tag", "SHORT-FILM"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].title").value("Night Market"));
        mvc.perform(get("/api/listings/search").param("tag", "not-present"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/profiles/search").param("tag", "document"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/listings/search").param("tag", "short"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].title").value("Night Market"));
        mvc.perform(get("/api/listings/by-owner/999999")).andExpect(status().isNotFound());
    }

    @Test
    void putReplacesAndPatchPreservesOmittedFieldsAndHonorsExplicitNull() throws Exception {
        long profileId = createProfile("Mira Sen", "mira@example.test", "Bio", "documentary");
        long entryId = createEntry("Night Market", "Synopsis", profileId, "short-film");

        mvc.perform(put("/api/profiles/{id}", profileId).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Mira Sen Updated","email":"mira@example.test","bio":"Replacement bio","tags":["drama"]}
                        """)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(profileId));
        mvc.perform(patch("/api/profiles/{id}", profileId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"bio\":null}")).andExpect(status().isOk()).andExpect(jsonPath("$.bio").doesNotExist());
        mvc.perform(get("/api/profiles/{id}", profileId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mira Sen Updated"))
                .andExpect(jsonPath("$.email").value("mira@example.test"))
                .andExpect(jsonPath("$.tags", hasItem("drama")));

        mvc.perform(put("/api/listings/{id}", entryId).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title":"Replacement Film","synopsis":"Replacement synopsis","tags":["feature"],"ownerId":%d}
                        """.formatted(profileId))).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(entryId));
        mvc.perform(patch("/api/listings/{id}", entryId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Patched Film\"}")).andExpect(status().isOk());
        mvc.perform(get("/api/listings/{id}", entryId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Patched Film"))
                .andExpect(jsonPath("$.synopsis").value("Replacement synopsis"))
                .andExpect(jsonPath("$.tags", hasItem("feature")))
                .andExpect(jsonPath("$.ownerId").value(profileId));
        mvc.perform(patch("/api/listings/{id}", entryId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"synopsis\":null,\"tags\":null}")).andExpect(status().isOk())
                .andExpect(jsonPath("$.synopsis").doesNotExist()).andExpect(jsonPath("$.tags", hasSize(0)));
    }

    @Test
    void invalidMissingOwnerAndDuplicateEmailReturnSpecifiedStatuses() throws Exception {
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"email\":\"not-an-email\"}")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles/999999")).andExpect(status().isNotFound());
        mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"No owner\",\"ownerId\":999999}")).andExpect(status().isNotFound());

        createProfile("Mira Sen", "mira@example.test", null, "documentary");
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Another Filmmaker","email":"MIRA@example.test","bio":null,"tags":[]}
                        """)).andExpect(status().isConflict());
    }

    @Test
    void updatesRequireFieldsAndValidateOwnerAndEmail() throws Exception {
        long profileId = createProfile("Mira Sen", "mira@example.test", "Bio", "documentary");
        long otherId = createProfile("Other", "other@example.test", null, "drama");
        long entryId = createEntry("Night Market", "Synopsis", profileId, "short-film");

        mvc.perform(put("/api/profiles/{id}", profileId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Missing email\"}")).andExpect(status().isBadRequest());
        mvc.perform(put("/api/listings/{id}", entryId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Missing owner\"}")).andExpect(status().isBadRequest());
        mvc.perform(put("/api/listings/999999").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Missing listing\",\"ownerId\":" + profileId + "}"))
                .andExpect(status().isNotFound());
        mvc.perform(patch("/api/profiles/{id}", profileId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"OTHER@example.test\"}")).andExpect(status().isConflict());
        mvc.perform(patch("/api/profiles/{id}", profileId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"invalid\"}")).andExpect(status().isBadRequest());
        mvc.perform(patch("/api/listings/{id}", entryId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"ownerId\":null}")).andExpect(status().isBadRequest());
        mvc.perform(patch("/api/listings/{id}", entryId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"ownerId\":999999}")).andExpect(status().isNotFound());
        mvc.perform(patch("/api/listings/{id}", entryId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"ownerId\":" + otherId + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ownerId").value(otherId));
        mvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    private long createProfile(String name, String email, String bio, String tag) throws Exception {
        MvcResult result = mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ProfileBody(name, email, bio, new String[]{tag}))))
                .andExpect(status().isCreated()).andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }

    private long createEntry(String title, String synopsis, long ownerId, String tag) throws Exception {
        MvcResult result = mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new EntryBody(title, synopsis, new String[]{tag}, ownerId))))
                .andExpect(status().isCreated()).andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }

    private record ProfileBody(String name, String email, String bio, String[] tags) { }
    private record EntryBody(String title, String synopsis, String[] tags, Long ownerId) { }
}

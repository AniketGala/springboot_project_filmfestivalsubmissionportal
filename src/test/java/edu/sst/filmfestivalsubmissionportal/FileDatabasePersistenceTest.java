package edu.sst.filmfestivalsubmissionportal;

import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.domain.PageRequest;

import java.util.Set;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileDatabasePersistenceTest {
    @TempDir Path temporaryDirectory;

    @Test
    void profileAndListingSurviveApplicationContextRestart() {
        Long profileId;
        Long entryId;
        String email = "restart-check@example.test";

        try (ConfigurableApplicationContext first = startApplicationContext()) {
            FilmmakerProfile profile = first.getBean(FilmmakerProfileRepository.class).saveAndFlush(
                    new FilmmakerProfile("Mira Sen", email, "Independent filmmaker", Set.of("documentary")));
            FilmEntry entry = first.getBean(FilmEntryRepository.class).saveAndFlush(
                    new FilmEntry("Night Market", "An evening market documentary", Set.of("short-film"), profile));
            profileId = profile.getId();
            entryId = entry.getId();
        }

        try (ConfigurableApplicationContext restarted = startApplicationContext()) {
            FilmmakerProfile profile = restarted.getBean(FilmmakerProfileRepository.class).findById(profileId).orElseThrow();
            FilmEntry entry = restarted.getBean(FilmEntryRepository.class).findById(entryId).orElseThrow();
            assertEquals("Mira Sen", profile.getName());
            assertEquals("Night Market", entry.getTitle());
            assertEquals(profileId, entry.getOwner().getId());
            assertTrue(restarted.getBean(FilmEntryRepository.class).findDistinctByTag("SHORT-FILM", PageRequest.of(0, 10))
                    .stream().anyMatch(found -> found.getId().equals(entryId)));
        }
    }

    private ConfigurableApplicationContext startApplicationContext() {
        return new SpringApplicationBuilder(FilmFestivalSubmissionPortalApplication.class)
                .web(WebApplicationType.NONE)
                .run("--spring.datasource.url=jdbc:h2:file:" + temporaryDirectory.resolve("persistence").toAbsolutePath().toString().replace('\\', '/') + ";DB_CLOSE_ON_EXIT=FALSE",
                        "--spring.jpa.hibernate.ddl-auto=update",
                        "--spring.jpa.open-in-view=false",
                        "--spring.main.banner-mode=off");
    }
}

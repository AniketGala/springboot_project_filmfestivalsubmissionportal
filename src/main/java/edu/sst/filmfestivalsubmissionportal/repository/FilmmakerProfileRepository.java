package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FilmmakerProfileRepository extends JpaRepository<FilmmakerProfile, Long> {
    Optional<FilmmakerProfile> findByEmailIgnoreCase(String email);

    @Query("select distinct profile from FilmmakerProfile profile join profile.tags tag " +
            "where lower(tag) = lower(:tag)")
    List<FilmmakerProfile> findDistinctByTag(@Param("tag") String tag);
}

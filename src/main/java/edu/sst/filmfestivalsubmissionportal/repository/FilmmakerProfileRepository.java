package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface FilmmakerProfileRepository extends JpaRepository<FilmmakerProfile, Long> {
    Optional<FilmmakerProfile> findByEmailIgnoreCase(String email);

    @Query(value = "select distinct profile from FilmmakerProfile profile join profile.tags tag where lower(tag) = lower(:tag)",
            countQuery = "select count(distinct profile.id) from FilmmakerProfile profile join profile.tags tag where lower(tag) = lower(:tag)")
    Page<FilmmakerProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}

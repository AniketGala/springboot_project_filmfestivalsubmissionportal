package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FilmEntryRepository extends JpaRepository<FilmEntry, Long> {
    @Query(value = "select distinct entry from FilmEntry entry join entry.tags tag where lower(tag) = lower(:tag)",
            countQuery = "select count(distinct entry.id) from FilmEntry entry join entry.tags tag where lower(tag) = lower(:tag)")
    Page<FilmEntry> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    Page<FilmEntry> findByOwner_Id(Long ownerId, Pageable pageable);
}

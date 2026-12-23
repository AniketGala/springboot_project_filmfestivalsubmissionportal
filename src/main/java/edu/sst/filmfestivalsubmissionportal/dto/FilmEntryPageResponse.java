package edu.sst.filmfestivalsubmissionportal.dto;

import org.springframework.data.domain.Page;
import java.util.List;

public record FilmEntryPageResponse(List<FilmEntryResponse> content, Integer page, Integer size,
        Long totalElements, Integer totalPages, Boolean first, Boolean last) {
    public static FilmEntryPageResponse from(Page<FilmEntryResponse> result) {
        return new FilmEntryPageResponse(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), result.getTotalElements() == 0 || result.isFirst(),
                (long) result.getNumber() + 1 >= result.getTotalPages());
    }
}


package edu.sst.filmfestivalsubmissionportal.dto;

import org.springframework.data.domain.Page;
import java.util.List;

public record FilmmakerProfilePageResponse(List<FilmmakerProfileResponse> content, Integer page, Integer size,
        Long totalElements, Integer totalPages, Boolean first, Boolean last) {
    public static FilmmakerProfilePageResponse from(Page<FilmmakerProfileResponse> result) {
        return new FilmmakerProfilePageResponse(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), result.getTotalElements() == 0 || result.isFirst(),
                (long) result.getNumber() + 1 >= result.getTotalPages());
    }
}


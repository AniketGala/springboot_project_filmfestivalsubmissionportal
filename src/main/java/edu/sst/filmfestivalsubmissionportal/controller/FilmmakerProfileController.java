package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;
import edu.sst.filmfestivalsubmissionportal.validation.TrimmedTag;
import jakarta.validation.Valid;
import edu.sst.filmfestivalsubmissionportal.validation.PaginationParameters;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
public class FilmmakerProfileController {
    private final FilmmakerProfileService service;
    public FilmmakerProfileController(FilmmakerProfileService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<FilmmakerProfileResponse> create(@Valid @RequestBody FilmmakerProfileCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public FilmmakerProfilePageResponse findAll(
            @RequestParam(required = false) @Pattern(regexp = "[0-9]+") String page,
            @RequestParam(required = false) @Pattern(regexp = "[0-9]+") String size) {
        return service.findAll(PaginationParameters.page(page), PaginationParameters.size(size));
    }

    @GetMapping("/{id}")
    public FilmmakerProfileResponse findById(@PathVariable @Positive Long id) { return service.findById(id); }

    @PutMapping("/{id}")
    public FilmmakerProfileResponse replace(@PathVariable @Positive Long id, @Valid @RequestBody FilmmakerProfileReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public FilmmakerProfileResponse patch(@PathVariable @Positive Long id, @Valid @RequestBody FilmmakerProfilePatchRequest request) {
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public FilmmakerProfilePageResponse searchByTag(@RequestParam @TrimmedTag String tag,
            @RequestParam(required = false) @Pattern(regexp = "[0-9]+") String page,
            @RequestParam(required = false) @Pattern(regexp = "[0-9]+") String size) {
        return service.searchByTag(tag, PaginationParameters.page(page), PaginationParameters.size(size));
    }
}

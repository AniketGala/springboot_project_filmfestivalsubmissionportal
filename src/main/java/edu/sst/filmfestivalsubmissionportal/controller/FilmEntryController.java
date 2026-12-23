package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.service.FilmEntryService;
import edu.sst.filmfestivalsubmissionportal.validation.TrimmedTag;
import jakarta.validation.Valid;
import edu.sst.filmfestivalsubmissionportal.validation.PaginationParameters;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/listings")
public class FilmEntryController {
    private final FilmEntryService service;
    public FilmEntryController(FilmEntryService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<FilmEntryResponse> create(@Valid @RequestBody FilmEntryCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public FilmEntryPageResponse findAll(
            @RequestParam(required = false) @Pattern(regexp = "[0-9]+") String page,
            @RequestParam(required = false) @Pattern(regexp = "[0-9]+") String size) {
        return service.findAll(PaginationParameters.page(page), PaginationParameters.size(size));
    }

    @GetMapping("/{id}")
    public FilmEntryResponse findById(@PathVariable @Positive Long id) { return service.findById(id); }

    @PutMapping("/{id}")
    public FilmEntryResponse replace(@PathVariable @Positive Long id, @Valid @RequestBody FilmEntryReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public FilmEntryResponse patch(@PathVariable @Positive Long id, @Valid @RequestBody FilmEntryPatchRequest request) {
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public FilmEntryPageResponse searchByTag(@RequestParam @TrimmedTag String tag,
            @RequestParam(required = false) @Pattern(regexp = "[0-9]+") String page,
            @RequestParam(required = false) @Pattern(regexp = "[0-9]+") String size) {
        return service.searchByTag(tag, PaginationParameters.page(page), PaginationParameters.size(size));
    }

    @GetMapping("/by-owner/{ownerId}")
    public FilmEntryPageResponse findByOwnerId(@PathVariable @Positive Long ownerId,
            @RequestParam(required = false) @Pattern(regexp = "[0-9]+") String page,
            @RequestParam(required = false) @Pattern(regexp = "[0-9]+") String size) {
        return service.findByOwnerId(ownerId, PaginationParameters.page(page), PaginationParameters.size(size));
    }
}

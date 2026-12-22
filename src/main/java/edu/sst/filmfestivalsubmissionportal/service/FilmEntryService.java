package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class FilmEntryService {
    private final FilmEntryRepository entries;
    private final FilmmakerProfileRepository profiles;

    public FilmEntryService(FilmEntryRepository entries, FilmmakerProfileRepository profiles) {
        this.entries = entries;
        this.profiles = profiles;
    }

    @Transactional
    public FilmEntryResponse create(FilmEntryCreateRequest request) {
        FilmmakerProfile owner = getOwner(request.ownerId());
        FilmEntry entry = new FilmEntry(request.title(), request.synopsis(), cleanTags(request.tags()), owner);
        return toResponse(entries.saveAndFlush(entry));
    }

    public List<FilmEntryResponse> findAll() {
        return entries.findAll().stream().map(FilmEntryService::toResponse).toList();
    }

    public FilmEntryResponse findById(Long id) { return toResponse(getEntry(id)); }

    @Transactional
    public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
        FilmEntry entry = getEntry(id);
        entry.setTitle(request.title());
        entry.setSynopsis(request.synopsis());
        entry.setTags(cleanTags(request.tags()));
        entry.setOwner(getOwner(request.ownerId()));
        return toResponse(entries.saveAndFlush(entry));
    }

    @Transactional
    public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
        FilmEntry entry = getEntry(id);
        if (request.hasTitle()) entry.setTitle(requireText(request.getTitle(), "title"));
        if (request.hasSynopsis()) entry.setSynopsis(request.getSynopsis());
        if (request.hasTags()) entry.setTags(cleanTags(request.getTags()));
        if (request.hasOwnerId()) {
            if (request.getOwnerId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId cannot be null.");
            entry.setOwner(getOwner(request.getOwnerId()));
        }
        return toResponse(entries.saveAndFlush(entry));
    }

    public List<FilmEntryResponse> searchByTag(String tag) {
        String searchTag = requireText(tag, "tag").toLowerCase(Locale.ROOT);
        return entries.findDistinctByTag(searchTag).stream().map(FilmEntryService::toResponse).toList();
    }

    public List<FilmEntryResponse> findByOwnerId(Long ownerId) {
        if (!profiles.existsById(ownerId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Filmmaker profile " + ownerId + " was not found.");
        return entries.findByOwner_Id(ownerId).stream().map(FilmEntryService::toResponse).toList();
    }

    private FilmEntry getEntry(Long id) {
        return entries.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film entry " + id + " was not found."));
    }

    private FilmmakerProfile getOwner(Long id) {
        return profiles.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Filmmaker profile " + id + " was not found."));
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " cannot be null or blank.");
        return value.trim();
    }

    private static Set<String> cleanTags(Set<String> tags) {
        if (tags == null) return new LinkedHashSet<>();
        Set<String> result = new LinkedHashSet<>();
        for (String tag : tags) result.add(requireText(tag, "tag"));
        return result;
    }

    private static FilmEntryResponse toResponse(FilmEntry entry) {
        return new FilmEntryResponse(entry.getId(), entry.getTitle(), entry.getSynopsis(),
                Set.copyOf(entry.getTags()), entry.getOwner().getId());
    }
}

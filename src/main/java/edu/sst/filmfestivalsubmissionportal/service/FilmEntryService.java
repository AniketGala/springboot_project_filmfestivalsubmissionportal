package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.FilmEntryNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.FilmmakerProfileNotFoundException;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class FilmEntryService {
    private final FilmEntryRepository entries;
    private final FilmmakerProfileRepository profiles;
    private final RequestValidation validation;

    public FilmEntryService(FilmEntryRepository entries, FilmmakerProfileRepository profiles, RequestValidation validation) {
        this.entries = entries;
        this.profiles = profiles;
        this.validation = validation;
    }

    @Transactional
    public FilmEntryResponse create(FilmEntryCreateRequest request) {
        validation.validate(request);
        var owner = getOwner(request.ownerId());
        var entry = new FilmEntry(request.title().strip(), request.synopsis().strip(), tags(request.tags()), owner);
        return toResponse(entries.saveAndFlush(entry));
    }

    public FilmEntryPageResponse findAll(int page, int size) {
        return FilmEntryPageResponse.from(RequestValidation.fetchPage(page, size, entries::findAll).map(FilmEntryService::toResponse));
    }

    public FilmEntryResponse findById(Long id) { return toResponse(getEntry(id)); }

    @Transactional
    public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
        validation.validate(request);
        var entry = getEntry(id);
        var owner = getOwner(request.ownerId());
        entry.setTitle(request.title().strip());
        entry.setSynopsis(request.synopsis().strip());
        entry.setTags(tags(request.tags()));
        entry.setOwner(owner);
        return toResponse(entries.saveAndFlush(entry));
    }

    @Transactional
    public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
        validation.validate(request);
        RequestValidation.required(request.hasTitle(), request.getTitle(), "title");
        RequestValidation.required(request.hasSynopsis(), request.getSynopsis(), "synopsis");
        RequestValidation.required(request.hasTags(), request.getTags(), "tags");
        RequestValidation.required(request.hasOwnerId(), request.getOwnerId(), "ownerId");
        var entry = getEntry(id);
        var owner = request.hasOwnerId() ? getOwner(request.getOwnerId()) : null;
        if (request.hasTitle()) entry.setTitle(request.getTitle().strip());
        if (request.hasSynopsis()) entry.setSynopsis(request.getSynopsis().strip());
        if (request.hasTags()) entry.setTags(tags(request.getTags()));
        if (request.hasOwnerId()) entry.setOwner(owner);
        return toResponse(entries.saveAndFlush(entry));
    }

    public FilmEntryPageResponse searchByTag(String tag, int page, int size) {
        String search = RequestValidation.tag(tag);
        return FilmEntryPageResponse.from(RequestValidation.fetchPage(page, size,
                pageable -> entries.findDistinctByTag(search, pageable)).map(FilmEntryService::toResponse));
    }

    public FilmEntryPageResponse findByOwnerId(Long ownerId, int page, int size) {
        getOwner(ownerId);
        return FilmEntryPageResponse.from(RequestValidation.fetchPage(page, size,
                pageable -> entries.findByOwner_Id(ownerId, pageable)).map(FilmEntryService::toResponse));
    }

    private FilmEntry getEntry(Long id) {
        return entries.findById(id).orElseThrow(() -> new FilmEntryNotFoundException(id));
    }
    private FilmmakerProfile getOwner(Long id) {
        return profiles.findById(id).orElseThrow(() -> new FilmmakerProfileNotFoundException(id));
    }
    private static Set<String> tags(List<String> values) {
        var result = new LinkedHashSet<String>();
        values.forEach(value -> result.add(value.strip()));
        return result;
    }
    private static FilmEntryResponse toResponse(FilmEntry entry) {
        return new FilmEntryResponse(entry.getId(), entry.getTitle(), entry.getSynopsis(),
                Set.copyOf(entry.getTags()), entry.getOwner().getId());
    }
}

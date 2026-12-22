package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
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
public class FilmmakerProfileService {
    private final FilmmakerProfileRepository profiles;

    public FilmmakerProfileService(FilmmakerProfileRepository profiles) { this.profiles = profiles; }

    @Transactional
    public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
        ensureEmailAvailable(request.email(), null);
        FilmmakerProfile profile = new FilmmakerProfile(request.name(), normalizeEmail(request.email()),
                request.bio(), cleanTags(request.tags()));
        try { return toResponse(profiles.saveAndFlush(profile)); }
        catch (DataIntegrityViolationException ex) { throw duplicateEmail(); }
    }

    public List<FilmmakerProfileResponse> findAll() {
        return profiles.findAll().stream().map(FilmmakerProfileService::toResponse).toList();
    }

    public FilmmakerProfileResponse findById(Long id) { return toResponse(getProfile(id)); }

    @Transactional
    public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
        FilmmakerProfile profile = getProfile(id);
        ensureEmailAvailable(request.email(), id);
        profile.setName(request.name());
        profile.setEmail(normalizeEmail(request.email()));
        profile.setBio(request.bio());
        profile.setTags(cleanTags(request.tags()));
        try { return toResponse(profiles.saveAndFlush(profile)); }
        catch (DataIntegrityViolationException ex) { throw duplicateEmail(); }
    }

    @Transactional
    public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
        FilmmakerProfile profile = getProfile(id);
        if (request.hasName()) profile.setName(requireText(request.getName(), "name"));
        if (request.hasEmail()) {
            String email = requireText(request.getEmail(), "email");
            ensureEmailAvailable(email, id);
            profile.setEmail(normalizeEmail(email));
        }
        if (request.hasBio()) profile.setBio(request.getBio());
        if (request.hasTags()) profile.setTags(cleanTags(request.getTags()));
        try { return toResponse(profiles.saveAndFlush(profile)); }
        catch (DataIntegrityViolationException ex) { throw duplicateEmail(); }
    }

    public List<FilmmakerProfileResponse> searchByTag(String tag) {
        String searchTag = requireText(tag, "tag").toLowerCase(Locale.ROOT);
        return profiles.findDistinctByTag(searchTag).stream().map(FilmmakerProfileService::toResponse).toList();
    }

    private FilmmakerProfile getProfile(Long id) {
        return profiles.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Filmmaker profile " + id + " was not found."));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        profiles.findByEmailIgnoreCase(email.trim()).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) throw duplicateEmail();
        });
    }

    private static String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " cannot be null or blank.");
        return value.trim();
    }

    private static Set<String> cleanTags(Set<String> tags) {
        if (tags == null) return new LinkedHashSet<>();
        Set<String> result = new LinkedHashSet<>();
        for (String tag : tags) {
            String clean = requireText(tag, "tag");
            result.add(clean);
        }
        return result;
    }

    private static ResponseStatusException duplicateEmail() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "A filmmaker profile with this email already exists.");
    }

    private static FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
        return new FilmmakerProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getBio(), Set.copyOf(profile.getTags()));
    }
}

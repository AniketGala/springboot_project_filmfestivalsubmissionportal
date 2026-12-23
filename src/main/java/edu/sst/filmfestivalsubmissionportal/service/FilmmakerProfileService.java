package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.DuplicateFilmmakerProfileEmailException;
import edu.sst.filmfestivalsubmissionportal.exception.FilmmakerProfileNotFoundException;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class FilmmakerProfileService {
    private final FilmmakerProfileRepository profiles;
    private final RequestValidation validation;

    public FilmmakerProfileService(FilmmakerProfileRepository profiles, RequestValidation validation) {
        this.profiles = profiles;
        this.validation = validation;
    }

    @Transactional
    public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
        validation.validate(request);
        ensureEmailAvailable(request.email(), null);
        var profile = new FilmmakerProfile(request.name().strip(), normalizeEmail(request.email()),
                request.bio().strip(), tags(request.tags()));
        return toResponse(save(profile));
    }

    public FilmmakerProfilePageResponse findAll(int page, int size) {
        return FilmmakerProfilePageResponse.from(RequestValidation.fetchPage(page, size, profiles::findAll).map(FilmmakerProfileService::toResponse));
    }

    public FilmmakerProfileResponse findById(Long id) { return toResponse(getProfile(id)); }

    @Transactional
    public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
        validation.validate(request);
        var profile = getProfile(id);
        ensureEmailAvailable(request.email(), id);
        profile.setName(request.name().strip());
        profile.setEmail(normalizeEmail(request.email()));
        profile.setBio(request.bio().strip());
        profile.setTags(tags(request.tags()));
        return toResponse(save(profile));
    }

    @Transactional
    public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
        validation.validate(request);
        RequestValidation.required(request.hasName(), request.getName(), "name");
        RequestValidation.required(request.hasEmail(), request.getEmail(), "email");
        RequestValidation.required(request.hasBio(), request.getBio(), "bio");
        RequestValidation.required(request.hasTags(), request.getTags(), "tags");
        var profile = getProfile(id);
        if (request.hasEmail()) ensureEmailAvailable(request.getEmail(), id);
        if (request.hasName()) profile.setName(request.getName().strip());
        if (request.hasEmail()) profile.setEmail(normalizeEmail(request.getEmail()));
        if (request.hasBio()) profile.setBio(request.getBio().strip());
        if (request.hasTags()) profile.setTags(tags(request.getTags()));
        return toResponse(save(profile));
    }

    public FilmmakerProfilePageResponse searchByTag(String tag, int page, int size) {
        String search = RequestValidation.tag(tag);
        return FilmmakerProfilePageResponse.from(RequestValidation.fetchPage(page, size,
                pageable -> profiles.findDistinctByTag(search, pageable)).map(FilmmakerProfileService::toResponse));
    }

    private FilmmakerProfile getProfile(Long id) {
        return profiles.findById(id).orElseThrow(() -> new FilmmakerProfileNotFoundException(id));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        profiles.findByEmailIgnoreCase(normalizeEmail(email)).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) throw new DuplicateFilmmakerProfileEmailException();
        });
    }

    private FilmmakerProfile save(FilmmakerProfile profile) {
        try {
            return profiles.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
                if (cause instanceof org.hibernate.exception.ConstraintViolationException violation
                        && "23505".equals(violation.getSQLState())) {
                    throw new DuplicateFilmmakerProfileEmailException(ex);
                }
            }
            throw ex;
        }
    }

    private static String normalizeEmail(String email) { return email.strip().toLowerCase(Locale.ROOT); }
    private static Set<String> tags(List<String> values) {
        var result = new LinkedHashSet<String>();
        values.forEach(value -> result.add(value.strip()));
        return result;
    }
    private static FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
        return new FilmmakerProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getBio(), Set.copyOf(profile.getTags()));
    }
}

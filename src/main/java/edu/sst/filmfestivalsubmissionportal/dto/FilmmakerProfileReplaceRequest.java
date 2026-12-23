package edu.sst.filmfestivalsubmissionportal.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import edu.sst.filmfestivalsubmissionportal.validation.TrimmedStringDeserializer;
import jakarta.validation.constraints.*;
import java.util.List;

public record FilmmakerProfileReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) @JsonDeserialize(using = TrimmedStringDeserializer.class) String name,
        @NotBlank @Email @Size(min = 1, max = 254) @JsonDeserialize(using = TrimmedStringDeserializer.class) String email,
        @NotBlank @Size(min = 5, max = 1000) @JsonDeserialize(using = TrimmedStringDeserializer.class) String bio,
        @NotNull @Size(max = 10) @JsonDeserialize(contentUsing = TrimmedStringDeserializer.class) List<@NotBlank @Size(max = 40) String> tags) { }

package edu.sst.filmfestivalsubmissionportal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;

/** Setter flags distinguish omitted JSON properties from explicit null values. */
public class FilmmakerProfilePatchRequest {
    private String name;
    private boolean nameProvided;
    @Email private String email;
    private boolean emailProvided;
    private String bio;
    private boolean bioProvided;
    private Set<@NotBlank String> tags;
    private boolean tagsProvided;

    @JsonProperty("name") public void setName(String value) { nameProvided = true; name = value; }
    @JsonProperty("email") public void setEmail(String value) { emailProvided = true; email = value; }
    @JsonProperty("bio") public void setBio(String value) { bioProvided = true; bio = value; }
    @JsonProperty("tags") public void setTags(Set<@NotBlank String> value) { tagsProvided = true; tags = value; }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getBio() { return bio; }
    public Set<String> getTags() { return tags; }
    public boolean hasName() { return nameProvided; }
    public boolean hasEmail() { return emailProvided; }
    public boolean hasBio() { return bioProvided; }
    public boolean hasTags() { return tagsProvided; }
}

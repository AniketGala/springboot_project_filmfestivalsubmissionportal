package edu.sst.filmfestivalsubmissionportal.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import edu.sst.filmfestivalsubmissionportal.validation.TrimmedStringDeserializer;
import jakarta.validation.constraints.*;
import java.util.List;

public class FilmmakerProfilePatchRequest {
    @Size(min = 2, max = 100) @JsonDeserialize(using = TrimmedStringDeserializer.class) String name;
    private boolean nameProvided;
    @Email @Size(min = 1, max = 254) @JsonDeserialize(using = TrimmedStringDeserializer.class) String email;
    private boolean emailProvided;
    @Size(min = 5, max = 1000) @JsonDeserialize(using = TrimmedStringDeserializer.class) String bio;
    private boolean bioProvided;
    @Size(max = 10) @JsonDeserialize(contentUsing = TrimmedStringDeserializer.class) List<@NotBlank @Size(max = 40) String> tags;
    private boolean tagsProvided;

    @JsonSetter(value = "name", nulls = Nulls.FAIL)
    public void setName(String value) { nameProvided = true; name = value; }
    public String getName() { return name; }
    public boolean hasName() { return nameProvided; }

    @JsonSetter(value = "email", nulls = Nulls.FAIL)
    public void setEmail(String value) { emailProvided = true; email = value; }
    public String getEmail() { return email; }
    public boolean hasEmail() { return emailProvided; }

    @JsonSetter(value = "bio", nulls = Nulls.FAIL)
    public void setBio(String value) { bioProvided = true; bio = value; }
    public String getBio() { return bio; }
    public boolean hasBio() { return bioProvided; }

    @JsonSetter(value = "tags", nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    public void setTags(List<String> value) { tagsProvided = true; tags = value; }
    public List<String> getTags() { return tags; }
    public boolean hasTags() { return tagsProvided; }
}

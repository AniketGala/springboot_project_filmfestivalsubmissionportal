package edu.sst.filmfestivalsubmissionportal.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import edu.sst.filmfestivalsubmissionportal.validation.StrictLongDeserializer;
import edu.sst.filmfestivalsubmissionportal.validation.TrimmedStringDeserializer;
import jakarta.validation.constraints.*;
import java.util.List;

public class FilmEntryPatchRequest {
    @Size(min = 2, max = 100) @JsonDeserialize(using = TrimmedStringDeserializer.class) String title;
    private boolean titleProvided;
    @Size(min = 5, max = 1000) @JsonDeserialize(using = TrimmedStringDeserializer.class) String synopsis;
    private boolean synopsisProvided;
    @Size(max = 10) @JsonDeserialize(contentUsing = TrimmedStringDeserializer.class) List<@NotBlank @Size(max = 40) String> tags;
    private boolean tagsProvided;
    @Positive @JsonDeserialize(using = StrictLongDeserializer.class) Long ownerId;
    private boolean ownerIdProvided;

    @JsonSetter(value = "title", nulls = Nulls.FAIL)
    public void setTitle(String value) { titleProvided = true; title = value; }
    public String getTitle() { return title; }
    public boolean hasTitle() { return titleProvided; }

    @JsonSetter(value = "synopsis", nulls = Nulls.FAIL)
    public void setSynopsis(String value) { synopsisProvided = true; synopsis = value; }
    public String getSynopsis() { return synopsis; }
    public boolean hasSynopsis() { return synopsisProvided; }

    @JsonSetter(value = "tags", nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    public void setTags(List<String> value) { tagsProvided = true; tags = value; }
    public List<String> getTags() { return tags; }
    public boolean hasTags() { return tagsProvided; }

    @JsonSetter(value = "ownerId", nulls = Nulls.FAIL)
    public void setOwnerId(Long value) { ownerIdProvided = true; ownerId = value; }
    public Long getOwnerId() { return ownerId; }
    public boolean hasOwnerId() { return ownerIdProvided; }
}

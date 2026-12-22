package edu.sst.filmfestivalsubmissionportal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;

/** Setter flags distinguish omitted JSON properties from explicit null values. */
public class FilmEntryPatchRequest {
    private String title;
    private boolean titleProvided;
    private String synopsis;
    private boolean synopsisProvided;
    private Set<@NotBlank String> tags;
    private boolean tagsProvided;
    private Long ownerId;
    private boolean ownerIdProvided;

    @JsonProperty("title") public void setTitle(String value) { titleProvided = true; title = value; }
    @JsonProperty("synopsis") public void setSynopsis(String value) { synopsisProvided = true; synopsis = value; }
    @JsonProperty("tags") public void setTags(Set<@NotBlank String> value) { tagsProvided = true; tags = value; }
    @JsonProperty("ownerId") public void setOwnerId(Long value) { ownerIdProvided = true; ownerId = value; }

    public String getTitle() { return title; }
    public String getSynopsis() { return synopsis; }
    public Set<String> getTags() { return tags; }
    public Long getOwnerId() { return ownerId; }
    public boolean hasTitle() { return titleProvided; }
    public boolean hasSynopsis() { return synopsisProvided; }
    public boolean hasTags() { return tagsProvided; }
    public boolean hasOwnerId() { return ownerIdProvided; }
}

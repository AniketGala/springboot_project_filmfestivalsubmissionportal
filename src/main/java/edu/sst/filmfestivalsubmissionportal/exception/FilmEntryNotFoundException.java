package edu.sst.filmfestivalsubmissionportal.exception;

public class FilmEntryNotFoundException extends RuntimeException {
    public FilmEntryNotFoundException(Long id) { super("Film entry " + id + " was not found."); }
}

package edu.sst.filmfestivalsubmissionportal.exception;

public class DuplicateFilmmakerProfileEmailException extends RuntimeException {
    public DuplicateFilmmakerProfileEmailException() { super("A filmmaker profile with this email already exists."); }
    public DuplicateFilmmakerProfileEmailException(Throwable cause) { super("A filmmaker profile with this email already exists.", cause); }
}

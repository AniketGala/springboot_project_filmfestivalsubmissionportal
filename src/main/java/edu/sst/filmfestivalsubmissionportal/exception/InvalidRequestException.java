package edu.sst.filmfestivalsubmissionportal.exception;

import java.util.Map;

public class InvalidRequestException extends RuntimeException {
    private final Map<String, String> errors;
    public InvalidRequestException(String message) { this(message, Map.of()); }
    public InvalidRequestException(String message, Map<String, String> errors) {
        super(message);
        this.errors = Map.copyOf(errors);
    }
    public Map<String, String> getErrors() { return errors; }
}

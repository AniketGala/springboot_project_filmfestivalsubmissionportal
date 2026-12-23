package edu.sst.filmfestivalsubmissionportal.validation;

import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;
import java.util.Map;

public final class PaginationParameters {
    private PaginationParameters() { }

    public static int page(String value) { return parse(value, 0, 0, Integer.MAX_VALUE, "page"); }
    public static int size(String value) { return parse(value, 10, 1, 100, "size"); }

    private static int parse(String value, int fallback, int min, int max, String name) {
        if (value == null) return fallback;
        try {
            int parsed = Integer.parseInt(value);
            if (parsed >= min && parsed <= max) return parsed;
        } catch (NumberFormatException ignored) {
            // Report an invalid parameter through the application's error response.
        }
        String message = "Must be an integer between " + min + " and " + max + ".";
        throw new InvalidRequestException("Invalid pagination parameter", Map.of(name, message));
    }
}

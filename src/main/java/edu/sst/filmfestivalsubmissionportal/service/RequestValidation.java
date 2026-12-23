package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;
import jakarta.validation.Validator;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.function.Function;

@Component
public class RequestValidation {
    private final Validator validator;
    public RequestValidation(Validator validator) { this.validator = validator; }

    public void validate(Object request) {
        var violations = validator.validate(request);
        if (!violations.isEmpty()) {
            var violation = violations.iterator().next();
            throw new InvalidRequestException(violation.getPropertyPath() + ": " + violation.getMessage());
        }
    }

    public static PageRequest page(int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw new InvalidRequestException("Invalid page or size.");
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    public static <T> Page<T> fetchPage(int page, int size, Function<Pageable, Page<T>> query) {
        PageRequest requested = page(page, size);
        if (requested.getOffset() > Integer.MAX_VALUE) {
            // JPA offsets are integers. Obtain the total without requesting
            // an offset that JPA cannot represent.
            long total = query.apply(PageRequest.of(0, 1, requested.getSort())).getTotalElements();
            return new PageImpl<>(List.of(), requested, total);
        }
        return query.apply(requested);
    }

    public static String tag(String value) {
        if (value == null || value.strip().isEmpty() || value.strip().length() > 40)
            throw new InvalidRequestException("Tag must contain 1 to 40 characters.");
        return value.strip();
    }

    public static void required(boolean supplied, Object value, String field) {
        if (supplied && value == null) throw new InvalidRequestException(field + " cannot be null.");
    }
}

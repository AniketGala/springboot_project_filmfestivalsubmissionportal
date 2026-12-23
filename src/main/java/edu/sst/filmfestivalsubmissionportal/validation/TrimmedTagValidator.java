package edu.sst.filmfestivalsubmissionportal.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TrimmedTagValidator implements ConstraintValidator<TrimmedTag, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value != null && !value.strip().isEmpty() && value.strip().length() <= 40;
    }
}

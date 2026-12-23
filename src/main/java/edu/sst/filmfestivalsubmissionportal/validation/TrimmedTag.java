package edu.sst.filmfestivalsubmissionportal.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TrimmedTagValidator.class)
public @interface TrimmedTag {
    String message() default "must contain 1 to 40 characters after trimming";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

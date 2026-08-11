package com.learning.employeemanagement.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom constraint annotation. Demonstrates how to build your own validator.
 *
 * @Constraint(validatedBy = ...) → tells Jakarta Validation which class does the actual checking.
 * @Target  → where this annotation can be placed.
 * @Retention(RUNTIME) → keep the annotation visible at runtime so validators can read it.
 */
@Documented
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PhoneValidator.class)
public @interface ValidPhone {
    String message() default "Phone number must be a valid 10–15 digit number (optionally with +)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

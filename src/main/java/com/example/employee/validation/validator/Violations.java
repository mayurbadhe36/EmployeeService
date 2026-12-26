package com.example.employee.validation.validator;

import jakarta.validation.ConstraintValidatorContext;

final class Violations {

    private Violations() { }

    /** Replaces the default message and marks the value invalid. */
    static boolean reject(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
        return false;
    }
}

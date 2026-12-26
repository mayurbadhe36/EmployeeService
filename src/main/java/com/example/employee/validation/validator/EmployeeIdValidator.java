package com.example.employee.validation.validator;

import com.example.employee.validation.annotation.ValidEmployeeId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class EmployeeIdValidator implements ConstraintValidator<ValidEmployeeId, Long> {

    private String requiredMessage;

    @Override
    public void initialize(ValidEmployeeId annotation) {
        requiredMessage = annotation.requiredMessage();
    }

    @Override
    public boolean isValid(Long value, ConstraintValidatorContext context) {
        if (value == null) {
            return Violations.reject(context, requiredMessage);
        }
        return value > 0;
    }
}

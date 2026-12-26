package com.example.employee.validation.validator;

import com.example.employee.requestModel.EmployeeRequestModel;
import com.example.employee.validation.annotation.ValidEmployee;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class EmployeeValidator implements ConstraintValidator<ValidEmployee, EmployeeRequestModel> {

    private static final Pattern LETTERS_AND_SPACES = Pattern.compile("^[A-Za-z ]+$");
    private static final Pattern TEN_DIGITS = Pattern.compile("^[0-9]{10}$");

    private ValidEmployee rules;

    @Override
    public void initialize(ValidEmployee annotation) {
        this.rules = annotation;
    }

    @Override
    public boolean isValid(EmployeeRequestModel request, ConstraintValidatorContext context) {
        if (request == null) {
            return true;
        }
        context.disableDefaultConstraintViolation();

        // "&" (not "&&") so that both fields are always checked
        return isNameValid(request.getName(), context)
                & isNumberValid(request.getNumber(), context);
    }

    private boolean isNameValid(String name, ConstraintValidatorContext context) {
        if (name == null || name.isBlank()) {
            return reject(context, "name", rules.nameRequiredMessage());
        }
        if (!LETTERS_AND_SPACES.matcher(name).matches()) {
            return reject(context, "name", rules.namePatternMessage());
        }
        int length = name.trim().length();
        if (length < rules.min() || length > rules.max()) {
            return reject(context, "name", rules.nameSizeMessage());
        }
        return true;
    }

    private boolean isNumberValid(String number, ConstraintValidatorContext context) {
        if (number == null || number.isBlank()) {
            return reject(context, "number", rules.numberRequiredMessage());
        }
        if (!TEN_DIGITS.matcher(number).matches()) {
            return reject(context, "number", rules.numberFormatMessage());
        }
        return true;
    }

    private boolean reject(ConstraintValidatorContext context, String field, String message) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)   // reports the error against this field
                .addConstraintViolation();
        return false;
    }
}
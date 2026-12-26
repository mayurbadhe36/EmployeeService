package com.example.employee.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.employee.requestModel.EmployeeRequestModel;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class EmployeeRequestModelValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private Set<String> invalidFields(String name, String number) {
        return validator.validate(new EmployeeRequestModel(name, number)).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    @Test
    void acceptsValidRequest() {
        assertEquals(Set.of(), invalidFields("Mayur Badhe", "9876543210"));
    }

    @Test
    void rejectsBothInvalidFields() {
        assertEquals(Set.of("name", "number"), invalidFields("M4yur", "12345"));
    }

    @Test
    void rejectsNulls() {
        assertEquals(Set.of("name", "number"), invalidFields(null, null));
    }

    @Test
    void reportsOnlyTheNameWhenTooShort() {
        assertEquals(Set.of("name"), invalidFields("M", "9876543210"));
    }

    @Test
    void reportsOnlyTheNumberWhenTooShort() {
        assertEquals(Set.of("number"), invalidFields("Mayur", "123"));
    }
}
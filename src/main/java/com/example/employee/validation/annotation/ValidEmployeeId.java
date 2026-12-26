package com.example.employee.validation.annotation;

import com.example.employee.constant.ValidationMessages;
import com.example.employee.validation.validator.EmployeeIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = EmployeeIdValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEmployeeId {
    String message() default ValidationMessages.ID_POSITIVE;
    String requiredMessage() default ValidationMessages.ID_REQUIRED;
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

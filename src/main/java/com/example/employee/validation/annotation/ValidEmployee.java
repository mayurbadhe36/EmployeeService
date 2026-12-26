package com.example.employee.validation.annotation;

import com.example.employee.constant.ValidationMessages;
import com.example.employee.validation.validator.EmployeeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = EmployeeValidator.class)
@Target(ElementType.TYPE)   // class level
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEmployee {
    String message() default "Invalid employee details";

    String nameRequiredMessage() default ValidationMessages.NAME_REQUIRED;
    String namePatternMessage() default ValidationMessages.NAME_PATTERN;
    String nameSizeMessage() default ValidationMessages.NAME_SIZE;
    String numberRequiredMessage() default ValidationMessages.NUMBER_REQUIRED;
    String numberFormatMessage() default ValidationMessages.NUMBER_FORMAT;

    int min() default 2;    // name length, used by {min} in the message
    int max() default 50;   // name length, used by {max} in the message

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
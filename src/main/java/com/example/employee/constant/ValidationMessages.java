package com.example.employee.constant;

public final class ValidationMessages {
    public static final String NAME_REQUIRED = "Employee name is required";
    public static final String NAME_PATTERN = "Employee name must contain only alphabets and spaces";
    public static final String NAME_SIZE = "Employee name must be between {min} and {max} characters";
    public static final String NUMBER_REQUIRED = "Employee number is required";
    public static final String NUMBER_FORMAT = "Employee number must contain exactly 10 digits";
    public static final String ID_REQUIRED = "Employee ID is required";
    public static final String ID_POSITIVE = "Employee ID must be a positive integer";

    private ValidationMessages() { }
}

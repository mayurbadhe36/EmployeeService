package com.example.employee.constant;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    EMPLOYEE_VALIDATION_FAILED("EMP-4000", "Validation failed", HttpStatus.BAD_REQUEST),
    INVALID_EMPLOYEE_NAME("EMP-4001", "Employee name validation failed", HttpStatus.BAD_REQUEST),
    INVALID_EMPLOYEE_NUMBER("EMP-4002", "Employee number validation failed", HttpStatus.BAD_REQUEST),
    INVALID_EMPLOYEE_ID("EMP-4003", "Invalid employee ID", HttpStatus.BAD_REQUEST),
    EMPLOYEE_NOT_FOUND("EMP-4004", "Employee not found", HttpStatus.NOT_FOUND),
    INVALID_REQUEST("EMP-4005", "Invalid request payload", HttpStatus.BAD_REQUEST),
    EMPLOYEE_ALREADY_EXISTS("EMP-4009", "Employee already exists", HttpStatus.CONFLICT),
    INTERNAL_SERVER_ERROR("EMP-5001", "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR),
    DATABASE_ERROR("EMP-5002", "Database operation failed", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final String message;
    private final HttpStatus status;

    ErrorCode(String code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    public String getCode() { return code; }
    public String getMessage() { return message; }
    public HttpStatus getStatus() { return status; }
}

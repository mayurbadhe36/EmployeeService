package com.example.employee.exception;

import com.example.employee.constant.AppConstants;
import com.example.employee.constant.ErrorCode;
import com.example.employee.constant.ValidationMessages;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import com.example.employee.dto.ErrorDto;
import jakarta.servlet.http.HttpServletRequest;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.TransactionException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorDto> handleBusiness(BusinessException ex, HttpServletRequest request) {
        log.warn("Business error {}: {}", ex.getErrorCode().getCode(), ex.getMessage());
        return build(ex.getErrorCode(), ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> handleValidation(MethodArgumentNotValidException ex,
                                                     HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        log.warn("Validation failed for fields {}", fieldErrors.keySet());

        ErrorCode code = codeFor(fieldErrors);
        return build(code, code.getStatus(), "Request validation failed for one or more fields",
                request, fieldErrors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDto> handleUnreadable(HttpMessageNotReadableException ex,
                                                     HttpServletRequest request) {
        // The raw parser message is not logged: it can echo personal data
        log.warn("Unreadable request body on {}", request.getRequestURI());
        return build(ErrorCode.INVALID_REQUEST,
                "Request body is missing, malformed, or has unsupported fields or types", request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorDto> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                       HttpServletRequest request) {
        log.warn("Wrong parameter type on {}", request.getRequestURI());
        return build(ErrorCode.INVALID_EMPLOYEE_ID, ValidationMessages.ID_POSITIVE, request);
    }

    @ExceptionHandler({HttpRequestMethodNotSupportedException.class,
            HttpMediaTypeNotSupportedException.class, NoResourceFoundException.class})
    public ResponseEntity<ErrorDto> handleFramework(Exception ex, HttpServletRequest request) {
        HttpStatusCode status = ((ErrorResponse) ex).getStatusCode();
        log.warn("Rejected request with status {}: {}", status.value(), ex.getMessage());
        return build(ErrorCode.INVALID_REQUEST, status, "Unsupported URL, HTTP method or content type",
                request, null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorDto> handleIntegrity(DataIntegrityViolationException ex,
                                                    HttpServletRequest request) {
        // Two concurrent creates can both pass the exists check; the unique constraint catches it
        String cause = String.valueOf(ex.getMostSpecificCause().getMessage());
        if (cause.contains(AppConstants.NUMBER_CONSTRAINT)) {
            return handleBusiness(new EmployeeAlreadyExistsException(), request);
        }
        return handleDatabase(ex, request);
    }

    @ExceptionHandler({DataAccessException.class, TransactionException.class})
    public ResponseEntity<ErrorDto> handleDatabase(Exception ex, HttpServletRequest request) {
        log.error("Database error", ex);
        return build(ErrorCode.DATABASE_ERROR, "The data store could not complete the request", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error", ex);
        return build(ErrorCode.INTERNAL_SERVER_ERROR, "An unexpected error occurred", request);
    }

    private ErrorCode codeFor(Map<String, String> fieldErrors) {
        if (fieldErrors.size() != 1) {
            return ErrorCode.EMPLOYEE_VALIDATION_FAILED;
        }
        return switch (fieldErrors.keySet().iterator().next()) {
            case "name" -> ErrorCode.INVALID_EMPLOYEE_NAME;
            case "number" -> ErrorCode.INVALID_EMPLOYEE_NUMBER;
            case "id" -> ErrorCode.INVALID_EMPLOYEE_ID;
            default -> ErrorCode.EMPLOYEE_VALIDATION_FAILED;
        };
    }

    private ResponseEntity<ErrorDto> build(ErrorCode code, String detail, HttpServletRequest request) {
        return build(code, code.getStatus(), detail, request, null);
    }

    private ResponseEntity<ErrorDto> build(ErrorCode code, HttpStatusCode status, String detail,
                                           HttpServletRequest request, Map<String, String> fieldErrors) {
        ErrorDto body = new ErrorDto(OffsetDateTime.now(), status.value(), code.getCode(),
                code.getMessage(), detail, request.getRequestURI(),
                MDC.get(AppConstants.CORRELATION_KEY), fieldErrors);
        return ResponseEntity.status(status).body(body);
    }
}
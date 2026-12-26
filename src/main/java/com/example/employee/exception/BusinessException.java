package com.example.employee.exception;

import com.example.employee.constant.ErrorCode;

/** Base class: one handler covers every business error. Messages must be safe to show to clients. */
public abstract class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    protected BusinessException(ErrorCode errorCode, String detail) {
        super(detail);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() { return errorCode; }
}

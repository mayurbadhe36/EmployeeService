package com.example.employee.exception;

import com.example.employee.constant.ErrorCode;

public class InvalidEmployeeException extends BusinessException {
    public InvalidEmployeeException(ErrorCode errorCode, String detail) {
        super(errorCode, detail);
    }

    public InvalidEmployeeException(String detail) {
        super(ErrorCode.INVALID_REQUEST, detail);
    }
}
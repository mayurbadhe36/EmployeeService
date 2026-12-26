package com.example.employee.exception;

import com.example.employee.constant.ErrorCode;

public class EmployeeAlreadyExistsException extends BusinessException {
    public EmployeeAlreadyExistsException() {
        super(ErrorCode.EMPLOYEE_ALREADY_EXISTS, "An employee with this contact number already exists");
    }
}

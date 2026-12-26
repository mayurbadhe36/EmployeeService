package com.example.employee.exception;

import com.example.employee.constant.ErrorCode;

public class EmployeeNotFoundException extends BusinessException {
    public EmployeeNotFoundException(Long id) {
        super(ErrorCode.EMPLOYEE_NOT_FOUND, "No employee exists with id " + id);
    }
}

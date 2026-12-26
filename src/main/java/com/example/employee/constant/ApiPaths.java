package com.example.employee.constant;

/** All REST endpoint URLs of the application. */
public final class ApiPaths {
    public static final String BASE_URL = "/api";
    public static final String EMPLOYEES = "/v1/emp";
    public static final String EMPLOYEE_BY_ID = "/emp/get-by-id";
    public static final String EMPLOYEE_ITEM = "/v1/emp/{id}";

    private ApiPaths() { }
}
package com.example.employee.service;

import com.example.employee.requestModel.EmployeeIdRequestModel;
import com.example.employee.requestModel.EmployeeRequestModel;
import com.example.employee.responseModel.ApiResponse;
import com.example.employee.responseModel.EmployeeResponseModel;
import java.util.List;

public interface EmployeeService {

    ApiResponse<EmployeeResponseModel> createEmployee(EmployeeRequestModel request) throws Exception;

    ApiResponse<List<EmployeeResponseModel>> getAllEmployees() throws Exception;

    EmployeeResponseModel getEmployeeById(EmployeeIdRequestModel request) throws Exception;

    ApiResponse<EmployeeResponseModel> updateEmployee(Long id, EmployeeRequestModel request) throws Exception;

    void deleteEmployee(Long id) throws Exception;
}
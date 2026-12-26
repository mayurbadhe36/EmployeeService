package com.example.employee.controller;

import com.example.employee.constant.ApiPaths;
import com.example.employee.exception.BusinessException;
import com.example.employee.exception.InvalidEmployeeException;
import com.example.employee.requestModel.EmployeeIdRequestModel;
import com.example.employee.requestModel.EmployeeRequestModel;
import com.example.employee.responseModel.ApiResponse;
import com.example.employee.responseModel.EmployeeResponseModel;
import com.example.employee.service.EmployeeService;
import jakarta.validation.Valid;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.BASE_URL)
public class EmployeeController {

    private static final Logger log = LoggerFactory.getLogger(EmployeeController.class);

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping(ApiPaths.EMPLOYEES)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<EmployeeResponseModel> create(@Valid @RequestBody EmployeeRequestModel employeeRequestModel)
            throws Exception {
        try {
            if (employeeRequestModel == null) {
                throw new InvalidEmployeeException(
                        "Employee details are required");
            }
            return service.createEmployee(employeeRequestModel);
        } catch (BusinessException ex) {
            log.warn("Create employee failed: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error while creating employee");
            throw ex;
        }
    }

    @GetMapping(ApiPaths.EMPLOYEES)
    public ApiResponse<List<EmployeeResponseModel>> getAll() throws Exception {
        try {
            return service.getAllEmployees();
        } catch (BusinessException ex) {
            log.warn("Get all employees failed: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error while fetching employees");
            throw ex;
        }
    }

    @PostMapping(ApiPaths.EMPLOYEE_BY_ID)
    public EmployeeResponseModel getById(@Valid @RequestBody EmployeeIdRequestModel employeeIdRequestModel)
            throws Exception {
        try {
            if (employeeIdRequestModel == null) {
                throw new InvalidEmployeeException(
                        "Employee details are required");
            }
            EmployeeResponseModel employeeResponseModel =service.getEmployeeById(employeeIdRequestModel);
            return employeeResponseModel;
        } catch (BusinessException ex) {
            log.warn("Get employee failed: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error while fetching employee");
            throw ex;
        }
    }

    @PutMapping(ApiPaths.EMPLOYEE_ITEM)
    public ApiResponse<EmployeeResponseModel> update(@PathVariable Long id,
                                                     @Valid @RequestBody EmployeeRequestModel employeeRequestModel)
            throws Exception {
        try {
            if (employeeRequestModel == null) {
                throw new InvalidEmployeeException(
                        "Employee details are required");
            }
            return service.updateEmployee(id, employeeRequestModel);
        } catch (BusinessException ex) {
            log.warn("Update employee failed: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error while updating employee id={}", id);
            throw ex;
        }
    }

    @DeleteMapping(ApiPaths.EMPLOYEE_ITEM)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws Exception {
        try {
            service.deleteEmployee(id);
        } catch (BusinessException ex) {
            log.warn("Delete employee failed: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error while deleting employee id={}", id);
            throw ex;
        }
    }
}
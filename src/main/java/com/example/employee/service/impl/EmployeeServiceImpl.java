
package com.example.employee.service.impl;

import com.example.employee.constant.AppConstants;
import com.example.employee.constant.ErrorCode;
import com.example.employee.constant.ValidationMessages;
import com.example.employee.dto.EmployeeDto;
import com.example.employee.entity.Employee;
import com.example.employee.exception.BusinessException;
import com.example.employee.exception.EmployeeAlreadyExistsException;
import com.example.employee.exception.EmployeeNotFoundException;
import com.example.employee.exception.InvalidEmployeeException;
import com.example.employee.mapper.EmployeeMapper;
import com.example.employee.repository.EmployeeRepository;
import com.example.employee.requestModel.EmployeeIdRequestModel;
import com.example.employee.requestModel.EmployeeRequestModel;
import com.example.employee.responseHelper.EmployeeResponseHelper;
import com.example.employee.responseModel.ApiResponse;
import com.example.employee.responseModel.EmployeeResponseModel;
import com.example.employee.service.EmployeeService;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger log =
            LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository repository;
    private final EmployeeMapper mapper;
    private final EmployeeResponseHelper responseHelper;

    public EmployeeServiceImpl(
            EmployeeRepository repository,
            EmployeeMapper mapper,
            EmployeeResponseHelper responseHelper) {

        this.repository = repository;
        this.mapper = mapper;
        this.responseHelper = responseHelper;
    }

    @Override
    @Transactional
    public ApiResponse<EmployeeResponseModel> createEmployee(EmployeeRequestModel request)
            throws BusinessException, Exception {

        try {
            if (request == null) {
                throw new InvalidEmployeeException(
                        "Employee details are required");
            }

            EmployeeDto dto = mapper.toDto(request);

            if (repository.existsByNumber(dto.getNumber())) {
                throw new EmployeeAlreadyExistsException();
            }

            Employee saved = repository.save(mapper.toEntity(dto));

            log.info("Employee created with id {}", saved.getId());

            return responseHelper.success(
                    AppConstants.EMPLOYEE_CREATED,
                    responseHelper.toResponse(mapper.toDto(saved)));

        } catch (BusinessException ex) {
            log.error("Business exception while creating employee: {}",
                    ex.getMessage());
            throw ex;

        } catch (Exception ex) {
            log.error("Unexpected exception while creating employee", ex);
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<EmployeeResponseModel>> getAllEmployees()
            throws BusinessException, Exception {

        try {
            List<EmployeeResponseModel> employees =
                    repository.findAll(Sort.by("id"))
                            .stream()
                            .map(mapper::toDto)
                            .map(responseHelper::toResponse)
                            .toList();

            return responseHelper.success(
                    AppConstants.EMPLOYEES_FETCHED,
                    employees);

        } catch (BusinessException ex) {
            log.error("Business exception while fetching employees: {}",
                    ex.getMessage());
            throw ex;

        } catch (Exception ex) {
            log.error("Unexpected exception while fetching employees", ex);
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponseModel getEmployeeById(EmployeeIdRequestModel request)
            throws BusinessException, Exception {

        try {
            if (request == null
                    || request.getId() == null
                    || request.getId() <= 0) {

                throw new InvalidEmployeeException(
                        "A positive employee ID is required");
            }

            Long id = request.getId();

            return responseHelper.toResponse(
                    mapper.toDto(findEntity(id)));

        } catch (BusinessException ex) {
            log.error("Business exception while fetching employee: {}",
                    ex.getMessage());
            throw ex;

        } catch (Exception ex) {
            log.error("Unexpected exception while fetching employee", ex);
            throw ex;
        }
    }

    @Override
    @Transactional
    public ApiResponse<EmployeeResponseModel> updateEmployee(
            Long id, EmployeeRequestModel request)
            throws BusinessException, Exception {

        try {
            requireValidId(id);

            if (request == null) {
                throw new InvalidEmployeeException(
                        "Employee details are required");
            }

            Employee employee = findEntity(id);

            EmployeeDto empDto = mapper.toDto(request);

            if (repository.existsByNumberAndIdNot(
                    empDto.getNumber(), id)) {

                throw new EmployeeAlreadyExistsException();
            }

            employee.setName(empDto.getName());
            employee.setNumber(empDto.getNumber());

            log.info("Employee updated with id {}", id);

            return responseHelper.success(
                    AppConstants.EMPLOYEE_UPDATED,
                    responseHelper.toResponse(mapper.toDto(employee)));

        } catch (BusinessException ex) {
            log.error("Business exception while updating employee: {}",
                    ex.getMessage());
            throw ex;

        } catch (Exception ex) {
            log.error("Unexpected exception while updating employee", ex);
            throw ex;
        }
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id)
            throws BusinessException, Exception {

        try {
            requireValidId(id);

            Employee employee = findEntity(id);

            repository.delete(employee);

            log.info("Employee deleted with id {}", id);

        } catch (BusinessException ex) {
            log.error("Business exception while deleting employee: {}",
                    ex.getMessage());
            throw ex;

        } catch (Exception ex) {
            log.error("Unexpected exception while deleting employee", ex);
            throw ex;
        }
    }

    private Employee findEntity(Long id)
            throws BusinessException, Exception {

        try {
            return repository.findById(id)
                    .orElseThrow(() -> new EmployeeNotFoundException(id));

        } catch (BusinessException ex) {
            log.error("Business exception while finding employee: {}",
                    ex.getMessage());
            throw ex;

        } catch (Exception ex) {
            log.error("Unexpected exception while finding employee", ex);
            throw ex;
        }
    }

    private void requireValidId(Long id)
            throws BusinessException, Exception {

        try {
            if (id == null || id <= 0) {
                throw new InvalidEmployeeException(
                        ErrorCode.INVALID_EMPLOYEE_ID,
                        ValidationMessages.ID_POSITIVE);
            }

        } catch (BusinessException ex) {
            log.error("Business exception while validating employee ID: {}",
                    ex.getMessage());
            throw ex;

        } catch (Exception ex) {
            log.error("Unexpected exception while validating employee ID",
                    ex);
            throw ex;
        }
    }
}

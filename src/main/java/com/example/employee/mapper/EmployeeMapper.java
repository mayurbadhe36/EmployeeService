package com.example.employee.mapper;

import com.example.employee.dto.EmployeeDto;
import com.example.employee.entity.Employee;
import com.example.employee.requestModel.EmployeeRequestModel;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public EmployeeDto toDto(EmployeeRequestModel request) {
        return new EmployeeDto(null, request.getName().trim(), request.getNumber());
    }

    public Employee toEntity(EmployeeDto dto) {
        return new Employee(dto.getName(), dto.getNumber()); // id is never copied
    }

    public EmployeeDto toDto(Employee entity) {
        return new EmployeeDto(entity.getId(), entity.getName(), entity.getNumber());
    }
}

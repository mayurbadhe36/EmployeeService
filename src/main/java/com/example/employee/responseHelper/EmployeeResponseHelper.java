package com.example.employee.responseHelper;

import com.example.employee.dto.EmployeeDto;
import com.example.employee.responseModel.ApiResponse;
import com.example.employee.responseModel.EmployeeResponseModel;
import org.springframework.stereotype.Component;

@Component
public class EmployeeResponseHelper {

    public EmployeeResponseModel toResponse(EmployeeDto dto) {
        return new EmployeeResponseModel(dto.getName(), dto.getNumber());
    }

    public <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(message, data);
    }
}

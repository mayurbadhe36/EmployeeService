package com.example.employee.requestModel;

import com.example.employee.validation.annotation.ValidEmployeeId;

public class EmployeeIdRequestModel {

    @ValidEmployeeId
    private Long id;

    public EmployeeIdRequestModel() { }

    public EmployeeIdRequestModel(Long id) { this.id = id; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
}

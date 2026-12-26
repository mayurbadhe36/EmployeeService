package com.example.employee.requestModel;

import com.example.employee.validation.annotation.ValidEmployee;

@ValidEmployee
public class EmployeeRequestModel {

    private String name;
    private String number;

    public EmployeeRequestModel() { }

    public EmployeeRequestModel(String name, String number) {
        this.name = name;
        this.number = number;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }
}
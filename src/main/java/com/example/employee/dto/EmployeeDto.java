package com.example.employee.dto;

public class EmployeeDto {

    private Long id;
    private String name;
    private String number;

    public EmployeeDto() { }

    public EmployeeDto(Long id, String name, String number) {
        this.id = id;
        this.name = name;
        this.number = number;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }
}

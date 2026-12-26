CREATE DATABASE employee_db;
USE employee_db;
CREATE TABLE employees (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(50) NOT NULL,
    contact_number VARCHAR(10) NOT NULL,
    CONSTRAINT uk_employee_number UNIQUE (contact_number)
);

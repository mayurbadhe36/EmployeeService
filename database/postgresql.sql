-- Run once, connected to the default 'postgres' database
CREATE DATABASE employee_db;
-- psql: switch to the new database
\c employee_db
CREATE TABLE employees (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name           VARCHAR(50) NOT NULL,
    contact_number VARCHAR(10) NOT NULL,
    CONSTRAINT uk_employee_number UNIQUE (contact_number),
    CONSTRAINT ck_employee_number CHECK (contact_number ~ '^[0-9]{10}$')
);

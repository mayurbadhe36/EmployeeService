package com.example.employee.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.employee.entity.Employee;
import com.example.employee.exception.EmployeeAlreadyExistsException;
import com.example.employee.exception.EmployeeNotFoundException;
import com.example.employee.exception.InvalidEmployeeException;
import com.example.employee.mapper.EmployeeMapper;
import com.example.employee.repository.EmployeeRepository;
import com.example.employee.requestModel.EmployeeIdRequestModel;
import com.example.employee.requestModel.EmployeeRequestModel;
import com.example.employee.responseHelper.EmployeeResponseHelper;
import com.example.employee.service.impl.EmployeeServiceImpl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository repository;
    private EmployeeServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new EmployeeServiceImpl(repository, new EmployeeMapper(), new EmployeeResponseHelper());
    }

    @Test
    void createsEmployeeWithTrimmedName() throws Exception {
        when(repository.save(any(Employee.class))).thenAnswer(call -> call.getArgument(0));

        var response = service.createEmployee(new EmployeeRequestModel("  Mayur ", "9876543210"));

        assertEquals("Mayur", response.getData().getName());
    }

    @Test
    void rejectsDuplicateNumber() {
        when(repository.existsByNumber("9876543210")).thenReturn(true);

        assertThrows(EmployeeAlreadyExistsException.class,
                () -> service.createEmployee(new EmployeeRequestModel("Mayur", "9876543210")));
        verify(repository, never()).save(any());
    }

    @Test
    void returnsAllEmployees() throws Exception {
        when(repository.findAll(Sort.by("id")))
                .thenReturn(List.of(new Employee("Mayur", "9876543210")));

        assertEquals(1, service.getAllEmployees().getData().size());
    }

    @Test
    void returnsEmployeeById() throws Exception {
        when(repository.findById(1L)).thenReturn(Optional.of(new Employee("Mayur", "9876543210")));

        assertEquals("Mayur", service.getEmployeeById(new EmployeeIdRequestModel(1L)).getName());
    }

    @Test
    void throwsWhenEmployeeMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class,
                () -> service.getEmployeeById(new EmployeeIdRequestModel(99L)));
    }

    @Test
    void rejectsMissingId() {
        assertThrows(InvalidEmployeeException.class,
                () -> service.getEmployeeById(new EmployeeIdRequestModel(null)));
        verifyNoInteractions(repository);
    }

    @Test
    void updatesEmployee() throws Exception {
        when(repository.findById(1L)).thenReturn(Optional.of(new Employee("Old", "9876543210")));

        var response = service.updateEmployee(1L, new EmployeeRequestModel("New", "9876543211"));

        assertEquals("New", response.getData().getName());
    }

    @Test
    void deletesEmployee() throws Exception {
        Employee employee = new Employee("Mayur", "9876543210");
        when(repository.findById(1L)).thenReturn(Optional.of(employee));

        service.deleteEmployee(1L);

        verify(repository).delete(employee);
    }
}
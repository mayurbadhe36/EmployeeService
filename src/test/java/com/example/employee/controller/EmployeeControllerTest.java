package com.example.employee.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.employee.exception.EmployeeNotFoundException;
import com.example.employee.responseModel.ApiResponse;
import com.example.employee.responseModel.EmployeeResponseModel;
import com.example.employee.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest
class EmployeeControllerTest {

    private static final String BY_ID = "/api/emp/get-by-id";

    @Autowired
    private MockMvc mockMvc; // field injection is the usual exception in Spring tests

    @MockitoBean
    private EmployeeService service;

    private ResultActions send(String url, String json) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void createReturns201WithoutId() throws Exception {
        when(service.createEmployee(any())).thenReturn(
                new ApiResponse<>("ok", new EmployeeResponseModel("Mayur", "9876543210")));

        send("/api/v1/emp", "{\"name\":\"Mayur\",\"number\":\"9876543210\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Mayur"))
                .andExpect(jsonPath("$.data.id").doesNotExist());
    }

    @Test
    void getByIdReturnsEmployee() throws Exception {
        when(service.getEmployeeById(any())).thenReturn(new EmployeeResponseModel("Mayur", "9876543210"));

        send(BY_ID, "{\"id\":1}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value("9876543210"));
    }

    @Test
    void notFoundReturns404() throws Exception {
        when(service.getEmployeeById(any())).thenThrow(new EmployeeNotFoundException(99L));

        send(BY_ID, "{\"id\":99}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("EMP-4004"))
                .andExpect(jsonPath("$.correlationId").exists());
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"id\":null}", "{\"id\":0}", "{\"id\":-1}"})
    void invalidIdReturns400(String json) throws Exception {
        send(BY_ID, json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("EMP-4003"))
                .andExpect(jsonPath("$.fieldErrors.id").exists());
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"id\":", "{\"id\":\"abc\"}", "{\"id\":1.5}", "{\"id\":1,\"x\":2}", ""})
    void malformedBodyReturns400(String json) throws Exception {
        send(BY_ID, json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("EMP-4005"));
    }

    @Test
    void unexpectedErrorHidesDetails() throws Exception {
        when(service.getEmployeeById(any())).thenThrow(new IllegalStateException("secret"));

        send(BY_ID, "{\"id\":1}")
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorCode").value("EMP-5001"))
                .andExpect(jsonPath("$.exceptionMessage").value("An unexpected error occurred"));
    }
}

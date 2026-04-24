package com.codechaistudio.employee_service.service;

import com.codechaistudio.employee_service.dto.EmployeeRequest;
import com.codechaistudio.employee_service.dto.EmployeeResponse;
import com.codechaistudio.employee_service.dto.PagedEmployeeResponse;

public interface EmployeeService {

    EmployeeResponse createEmployee(EmployeeRequest employeeRequest);

    PagedEmployeeResponse getEmployees(String search, int page, int size, String sortBy, String sortDirection);

    EmployeeResponse getEmployeeById(Long id);

    EmployeeResponse updateEmployee(Long id, EmployeeRequest employeeRequest);

    void deleteEmployeeById(Long id);
}

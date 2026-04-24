package com.codechaistudio.employee_service.mapper;

import com.codechaistudio.employee_service.dto.EmployeeRequest;
import com.codechaistudio.employee_service.dto.EmployeeResponse;
import com.codechaistudio.employee_service.entity.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public Employee toEntity(EmployeeRequest employeeRequest) {
        Employee employee = new Employee();
        employee.setName(employeeRequest.name());
        employee.setDepartment(employeeRequest.department());
        return employee;
    }

    public void updateEntity(Employee employee, EmployeeRequest employeeRequest) {
        employee.setName(employeeRequest.name());
        employee.setDepartment(employeeRequest.department());
    }

    public EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(employee.getId(), employee.getName(), employee.getDepartment());
    }
}

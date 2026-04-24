package com.codechaistudio.employee_service.service;

import com.codechaistudio.employee_service.dto.EmployeeRequest;
import com.codechaistudio.employee_service.dto.EmployeeResponse;
import com.codechaistudio.employee_service.dto.PagedEmployeeResponse;
import com.codechaistudio.employee_service.entity.Employee;
import com.codechaistudio.employee_service.exception.InvalidRequestException;
import com.codechaistudio.employee_service.exception.ResourceNotFoundException;
import com.codechaistudio.employee_service.mapper.EmployeeMapper;
import com.codechaistudio.employee_service.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    @BeforeEach
    void setUp() {
        employeeMapper = new EmployeeMapper();
        employeeService = new EmployeeServiceImpl(employeeRepository, employeeMapper);
    }

    @Test
    void createEmployeeMapsAndPersistsEntity() {
        EmployeeRequest request = new EmployeeRequest("Alice", "HR");
        Employee savedEmployee = new Employee(1L, "Alice", "HR");

        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);

        EmployeeResponse response = employeeService.createEmployee(request);

        assertEquals(1L, response.id());
        assertEquals("Alice", response.name());
        assertEquals("HR", response.department());
    }

    @Test
    void getEmployeesReturnsPagedResponse() {
        Employee employee = new Employee(2L, "Bob", "Engineering");
        when(employeeRepository.findAll(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(employee), PageRequest.of(0, 5), 1));

        PagedEmployeeResponse response = employeeService.getEmployees(null, 0, 5, "name", "ASC");

        assertEquals(1, response.content().size());
        assertEquals("Bob", response.content().get(0).name());
        assertEquals(1, response.totalElements());
        assertFalse(response.empty());
    }

    @Test
    void getEmployeesUsesSearchWhenSearchTermPresent() {
        Employee employee = new Employee(3L, "Carol", "Sales");
        when(employeeRepository.search(eq("sales"), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(employee), PageRequest.of(0, 10), 1));

        PagedEmployeeResponse response = employeeService.getEmployees("sales", 0, 10, "id", "DESC");

        assertEquals(1, response.content().size());
        assertEquals("Carol", response.content().get(0).name());
    }

    @Test
    void getEmployeeByIdThrowsWhenMissing() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.getEmployeeById(99L));
    }

    @Test
    void getEmployeesRejectsInvalidSortDirection() {
        assertThrows(InvalidRequestException.class,
                () -> employeeService.getEmployees(null, 0, 10, "id", "SIDEWAYS"));
    }

    @Test
    void getEmployeesRejectsInvalidSortField() {
        assertThrows(InvalidRequestException.class,
                () -> employeeService.getEmployees(null, 0, 10, "salary", "ASC"));
    }

    @Test
    void getEmployeesRejectsInvalidPageSize() {
        assertThrows(InvalidRequestException.class,
                () -> employeeService.getEmployees(null, 0, 0, "id", "ASC"));
    }

    @Test
    void getEmployeesRejectsPageSizeAboveMaximum() {
        assertThrows(InvalidRequestException.class,
                () -> employeeService.getEmployees(null, 0, 101, "id", "ASC"));
    }

    @Test
    void deleteEmployeeByIdThrowsWhenMissing() {
        when(employeeRepository.existsById(77L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> employeeService.deleteEmployeeById(77L));
        verify(employeeRepository, never()).deleteById(77L);
    }
}

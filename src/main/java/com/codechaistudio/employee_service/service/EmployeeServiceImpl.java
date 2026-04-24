package com.codechaistudio.employee_service.service;

import com.codechaistudio.employee_service.dto.EmployeeRequest;
import com.codechaistudio.employee_service.dto.EmployeeResponse;
import com.codechaistudio.employee_service.dto.PagedEmployeeResponse;
import com.codechaistudio.employee_service.entity.Employee;
import com.codechaistudio.employee_service.exception.InvalidRequestException;
import com.codechaistudio.employee_service.exception.ResourceNotFoundException;
import com.codechaistudio.employee_service.mapper.EmployeeMapper;
import com.codechaistudio.employee_service.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "department");
    private static final int MAX_PAGE_SIZE = 100;

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    @Override
    public EmployeeResponse createEmployee(EmployeeRequest employeeRequest) {
        Employee employee = employeeMapper.toEntity(employeeRequest);
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedEmployeeResponse getEmployees(
            String search,
            int page,
            int size,
            String sortBy,
            String sortDirection
    ) {
        validatePageRequest(page, size, sortBy, sortDirection);

        String normalizedSortBy = sortBy.trim();
        String normalizedSortDirection = sortDirection.trim().toUpperCase();
        Sort sort = Sort.by(Sort.Direction.fromString(normalizedSortDirection), normalizedSortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Employee> employees = StringUtils.hasText(search)
                ? employeeRepository.search(search.trim(), pageable)
                : employeeRepository.findAll(pageable);

        return new PagedEmployeeResponse(
                employees.getContent().stream().map(employeeMapper::toResponse).toList(),
                employees.getNumber(),
                employees.getSize(),
                employees.getTotalElements(),
                employees.getTotalPages(),
                employees.isFirst(),
                employees.isLast(),
                employees.isEmpty(),
                normalizedSortBy,
                normalizedSortDirection
        );
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        return employeeMapper.toResponse(findEmployeeById(id));
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest employeeRequest) {
        Employee existing = findEmployeeById(id);
        employeeMapper.updateEntity(existing, employeeRequest);
        return employeeMapper.toResponse(employeeRepository.save(existing));
    }

    @Override
    public void deleteEmployeeById(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee with id " + id + " not found");
        }
        employeeRepository.deleteById(id);
    }

    private Employee findEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee with id " + id + " not found"));
    }

    private void validatePageRequest(int page, int size, String sortBy, String sortDirection) {
        if (page < 0) {
            throw new InvalidRequestException("Page index must be greater than or equal to 0");
        }
        if (size <= 0) {
            throw new InvalidRequestException("Page size must be greater than 0");
        }
        if (size > MAX_PAGE_SIZE) {
            throw new InvalidRequestException("Page size must be less than or equal to " + MAX_PAGE_SIZE);
        }
        if (!StringUtils.hasText(sortBy)) {
            throw new InvalidRequestException("Sort field is required");
        }
        String normalizedSortBy = sortBy.trim();
        if (!ALLOWED_SORT_FIELDS.contains(normalizedSortBy)) {
            throw new InvalidRequestException("Invalid sort field: " + normalizedSortBy);
        }
        if (!StringUtils.hasText(sortDirection)) {
            throw new InvalidRequestException("Sort direction is required");
        }
        try {
            Sort.Direction.fromString(sortDirection.trim());
        } catch (IllegalArgumentException exception) {
            throw new InvalidRequestException("Invalid sort direction: " + sortDirection);
        }
    }
}

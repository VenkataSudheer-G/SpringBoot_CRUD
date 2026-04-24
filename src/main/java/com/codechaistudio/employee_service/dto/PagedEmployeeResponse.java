package com.codechaistudio.employee_service.dto;

import java.util.List;

public record PagedEmployeeResponse(
        List<EmployeeResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last,
        boolean empty,
        String sortBy,
        String sortDirection
) {
}

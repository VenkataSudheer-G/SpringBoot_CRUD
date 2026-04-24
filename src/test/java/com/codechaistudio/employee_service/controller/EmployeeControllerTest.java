package com.codechaistudio.employee_service.controller;

import com.codechaistudio.employee_service.repository.EmployeeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void clearDatabase() {
        employeeRepository.deleteAll();
    }

    @Test
    void createEmployeeReturnsCreatedEmployee() throws Exception {
        String requestBody = objectMapper.writeValueAsString(new TestEmployeeRequest("Alice", "HR"));

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.department").value("HR"));
    }

    @Test
    void createEmployeeRejectsInvalidPayload() throws Exception {
        String requestBody = objectMapper.writeValueAsString(new TestEmployeeRequest("", ""));

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.department").exists());
    }

    @Test
    void getMissingEmployeeReturnsNotFound() throws Exception {
        mockMvc.perform(get("/employees/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee with id 9999 not found"));
    }

    @Test
    void getEmployeesReturnsPaginatedResults() throws Exception {
        createEmployee("Alice", "HR");
        createEmployee("Bob", "Engineering");

        mockMvc.perform(get("/employees")
                        .param("page", "0")
                        .param("size", "1")
                        .param("sortBy", "name")
                        .param("sortDir", "DESC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.sortBy").value("name"))
                .andExpect(jsonPath("$.sortDirection").value("DESC"));
    }

    @Test
    void searchEmployeesFiltersResults() throws Exception {
        createEmployee("Carla", "Sales");
        createEmployee("Daniel", "Engineering");

        mockMvc.perform(get("/employees")
                        .param("search", "engine"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Daniel"));
    }

    @Test
    void getEmployeesRejectsInvalidSortDirection() throws Exception {
        mockMvc.perform(get("/employees")
                        .param("sortDir", "SIDEWAYS"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid sort direction: SIDEWAYS"));
    }

    @Test
    void getEmployeesRejectsInvalidSortField() throws Exception {
        mockMvc.perform(get("/employees")
                        .param("sortBy", "salary"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid sort field: salary"));
    }

    @Test
    void getEmployeesRejectsInvalidPageSize() throws Exception {
        mockMvc.perform(get("/employees")
                        .param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Page size must be greater than 0"));
    }

    @Test
    void getEmployeesRejectsPageSizeAboveMaximum() throws Exception {
        mockMvc.perform(get("/employees")
                        .param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Page size must be less than or equal to 100"));
    }

    @Test
    void updateEmployeeUpdatesStoredEmployee() throws Exception {
        long employeeId = createEmployee("Bob", "Finance");
        String requestBody = objectMapper.writeValueAsString(new TestEmployeeRequest("Robert", "Operations"));

        mockMvc.perform(put("/employees/{id}", employeeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(employeeId))
                .andExpect(jsonPath("$.name").value("Robert"))
                .andExpect(jsonPath("$.department").value("Operations"));
    }

    @Test
    void deleteMissingEmployeeReturnsNotFound() throws Exception {
        mockMvc.perform(delete("/employees/7777"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee with id 7777 not found"));
    }

    @Test
    void swaggerUiIsAvailable() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());
    }

    private long createEmployee(String name, String department) throws Exception {
        String requestBody = objectMapper.writeValueAsString(new TestEmployeeRequest(name, department));
        String responseBody = mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(responseBody).get("id").asLong();
    }

    private record TestEmployeeRequest(String name, String department) {
    }
}

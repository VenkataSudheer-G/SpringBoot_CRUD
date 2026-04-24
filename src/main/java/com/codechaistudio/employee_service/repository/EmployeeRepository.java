package com.codechaistudio.employee_service.repository;

import com.codechaistudio.employee_service.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee,Long> {

    @Query("""
            select e from Employee e
            where lower(e.name) like lower(concat('%', :search, '%'))
               or lower(e.department) like lower(concat('%', :search, '%'))
            """)
    Page<Employee> search(@Param("search") String search, Pageable pageable);
}

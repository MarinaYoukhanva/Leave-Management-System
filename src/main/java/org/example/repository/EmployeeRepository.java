package org.example.repository;

import org.example.entity.Employee;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository {

    void initTable() throws SQLException;

    Employee save(Employee employee) throws SQLException;

    int update(Employee employee) throws SQLException;

    int deleteById(Long id) throws SQLException;

    Optional<Employee> findById(Long id) throws SQLException;

    List<Employee> findAll() throws SQLException;
}

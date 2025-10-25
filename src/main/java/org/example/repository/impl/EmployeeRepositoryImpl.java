package org.example.repository.impl;

import org.example.database.Datasource;
import org.example.entity.Employee;
import org.example.repository.EmployeeRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmployeeRepositoryImpl implements EmployeeRepository {

    public EmployeeRepositoryImpl() throws SQLException {
        initTable();
    }

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS employees
            (
                    id BIGSERIAL PRIMARY KEY,
                    firstname VARCHAR(50) NOT NULL,
                    lastname VARCHAR(50) NOT NULL,
                    username VARCHAR(50) NOT NULL UNIQUE,
                    password VARCHAR(100) NOT NULL
            )
            """;

    private static final String INSERT_SQL = """
            INSERT INTO employees (firstname, lastname, username, password)
            VALUES(?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE employees
            SET firstname = ?, lastname = ?, username = ?, password = ?
            WHERE id = ?
            """;

    private static final String DELETE_BY_ID_SQL = """
            DELETE FROM employees
            WHERE id = ?
            """;

    private static final String FIND_BY_ID_SQL = """
            SELECT * FROM employees
            WHERE id = ?
            """;

    private static final String FIND_ALL_SQL = """
            SELECT * FROM employees
            ORDER BY id DESC
            """;

    @Override
    public void initTable() throws SQLException {
        var statement = Datasource.getConnection().prepareStatement(CREATE_TABLE);
        statement.execute();
        statement.close();
    }

    @Override
    public Employee save(Employee employee) throws SQLException {
        try (PreparedStatement statement = Datasource.getConnection()
                .prepareStatement(INSERT_SQL, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, employee.getFirstname());
            statement.setString(2, employee.getLastname());
            statement.setString(3, employee.getUsername());
            statement.setString(4, employee.getPassword());
            statement.execute();

            ResultSet generatedKeys = statement.getGeneratedKeys();
            if (generatedKeys.next())
                employee.setId(generatedKeys.getLong(1));
            return employee;
        }
    }

    @Override
    public int update(Employee employee) throws SQLException {
        try (PreparedStatement statement = Datasource.getConnection()
                .prepareStatement(UPDATE_SQL)) {
            statement.setString(1, employee.getFirstname());
            statement.setString(2, employee.getLastname());
            statement.setString(3, employee.getUsername());
            statement.setString(4, employee.getPassword());
            statement.setLong(5, employee.getId());
            return statement.executeUpdate();
        }
    }

    @Override
    public int deleteById(Long id) throws SQLException {
        try (var statement = Datasource.getConnection()
                .prepareStatement(DELETE_BY_ID_SQL)) {
            statement.setLong(1, id);
            return statement.executeUpdate();
        }
    }

    @Override
    public Optional<Employee> findById(Long id) throws SQLException {
        try (var statement = Datasource.getConnection().prepareStatement(FIND_BY_ID_SQL)) {
            statement.setLong(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next())
                return Optional.of(getEmployeeInfo(resultSet));
            return Optional.empty();
        }
    }

    @Override
    public List<Employee> findAll() throws SQLException {
        List<Employee> employees = new ArrayList<>();
        try (var statement = Datasource.getConnection().prepareStatement(FIND_ALL_SQL)) {
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                employees.add(getEmployeeInfo(resultSet));
            }
            return employees;
        }
    }

    private Employee getEmployeeInfo(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong(1);
        String firstname = resultSet.getString(2);
        String lastname = resultSet.getString(3);
        String username = resultSet.getString(4);
        String password = resultSet.getString(5);
        return new Employee(id, firstname, lastname, username, password);
    }
}

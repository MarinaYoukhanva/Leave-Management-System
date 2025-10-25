package org.example.repository.impl;

import org.example.database.Datasource;
import org.example.entity.Leave;
import org.example.entity.enumeration.LeaveStatus;
import org.example.entity.enumeration.LeaveType;
import org.example.repository.EmployeeRepository;
import org.example.repository.LeaveRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LeaveRepositoryImpl implements LeaveRepository {

    EmployeeRepository employeeRepository;

    public LeaveRepositoryImpl(EmployeeRepository employeeRepository) throws SQLException {
        this.employeeRepository = employeeRepository;
        initTable();
    }

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS leaves
            (
                     id BIGSERIAL PRIMARY KEY,
                     employee_id BIGINT NOT NULL REFERENCES employees(id),
                     start_datetime TIMESTAMP NOT NULL,
                     end_datetime TIMESTAMP NOT NULL,
                     type VARCHAR(20) NOT NULL,
                     status VARCHAR(20) NOT NULL,
                     reason VARCHAR,
                     request_datetime TIMESTAMP NOT NULL
            )
            """;

    private static final String INSERT_SQL = """
            INSERT INTO leaves (employee_id, start_datetime, end_datetime, type, status, reason, request_datetime)
            VALUES(?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE leaves
            SET start_datetime = ?, end_datetime = ?, type = ?, status = ?, reason = ?
            WHERE id = ?
            """;

    private static final String DELETE_BY_ID_SQL = """
            DELETE FROM leaves
            WHERE id = ?
            """;

    private static final String FIND_BY_ID_SQL = """
            SELECT * FROM leaves
            WHERE id = ?
            """;

    private static final String FIND_ALL_SQL = """
            SELECT * FROM leaves
            ORDER BY id DESC
            """;

    @Override
    public void initTable() throws SQLException {
        var statement = Datasource.getConnection().prepareStatement(CREATE_TABLE);
        statement.execute();
        statement.close();
    }

    @Override
    public Leave save(Leave leave) throws SQLException {
        try (PreparedStatement statement = Datasource.getConnection()
                .prepareStatement(INSERT_SQL, PreparedStatement.RETURN_GENERATED_KEYS)) {
//            Employee employee = employeeRepository.findById(leave.getEmployeeId())
//                            .orElseThrow(()-> new NotFoundException("Employee not found"));
            statement.setLong(1, leave.getEmployeeId());
            statement.setTimestamp(2, Timestamp.valueOf(leave.getStartDateTime()));
            statement.setTimestamp(3, Timestamp.valueOf(leave.getEndDateTime()));
            statement.setString(4, leave.getLeaveType().toString());
            statement.setString(5, leave.getLeaveStatus().toString());
            statement.setString(6, leave.getReason());
            statement.setTimestamp(7, Timestamp.valueOf(leave.getRequestDateTime()));
            statement.execute();

            ResultSet generatedKeys = statement.getGeneratedKeys();
            if (generatedKeys.next())
                leave.setId(generatedKeys.getLong(1));
            return leave;
        }
    }

    @Override
    public int update(Leave leave) throws SQLException {
        try (PreparedStatement statement = Datasource.getConnection()
                .prepareStatement(UPDATE_SQL)) {
            statement.setTimestamp(1, Timestamp.valueOf(leave.getStartDateTime()));
            statement.setTimestamp(2, Timestamp.valueOf(leave.getEndDateTime()));
            statement.setString(3, leave.getLeaveType().toString());
            statement.setString(4, leave.getLeaveStatus().toString());
            statement.setString(5, leave.getReason());
            statement.setLong(6, leave.getId());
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
    public Optional<Leave> findById(int id) throws SQLException {
        try (var statement = Datasource.getConnection().prepareStatement(FIND_BY_ID_SQL)) {
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next())
                return Optional.of(getLeaveInfo(resultSet));
            return Optional.empty();
        }
    }

    @Override
    public List<Leave> findAll() throws SQLException {
        List<Leave> leaves = new ArrayList<>();
        try (var statement = Datasource.getConnection().prepareStatement(FIND_ALL_SQL)) {
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                leaves.add(getLeaveInfo(resultSet));
            }
            return leaves;
        }
    }

    private Leave getLeaveInfo(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong(1);
        Long employeeId = resultSet.getLong(2);
        LocalDateTime startDateTime = resultSet.getTimestamp(3).toLocalDateTime();
        LocalDateTime endDateTime = resultSet.getTimestamp(4).toLocalDateTime();
        LeaveType leaveType = LeaveType.valueOf(resultSet.getString(5));
        LeaveStatus leaveStatus = LeaveStatus.valueOf(resultSet.getString(6));
        String reason = resultSet.getString(7);
        LocalDateTime requestDateTime = resultSet.getTimestamp(8).toLocalDateTime();
        return new Leave(
                id, employeeId, startDateTime, endDateTime, leaveType, leaveStatus, reason, requestDateTime);
    }
}

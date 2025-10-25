package org.example.repository;

import org.example.entity.Leave;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface LeaveRepository {

    void initTable() throws SQLException;

    Leave save(Leave leave) throws SQLException;

    int update(Leave leave) throws SQLException;

    int deleteById(Long id) throws SQLException;

    Optional<Leave> findById(int id) throws SQLException;

    List<Leave> findAll() throws SQLException;
}

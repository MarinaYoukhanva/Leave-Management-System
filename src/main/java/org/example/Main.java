package org.example;

import org.example.entity.Employee;
import org.example.entity.Leave;
import org.example.entity.enumeration.LeaveStatus;
import org.example.entity.enumeration.LeaveType;
import org.example.repository.EmployeeRepository;
import org.example.repository.LeaveRepository;
import org.example.repository.impl.EmployeeRepositoryImpl;
import org.example.repository.impl.LeaveRepositoryImpl;

import java.sql.SQLException;
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) throws SQLException {

        EmployeeRepository employeeRepository = new EmployeeRepositoryImpl();
        LeaveRepository leaveRepository = new LeaveRepositoryImpl(employeeRepository);

//        employeeRepository.save(
//                Employee.builder()
//                        .firstname("marina")
//                        .lastname("youkhanva")
//                        .username("marina")
//                        .password("123456")
//                        .build());

//        employeeRepository.update(
//                new Employee(
//                        1L,
//                        "marina",
//                        "youkhanva",
//                        "marinaa",
//                        "123456")
//        );

//        System.out.println(
//                employeeRepository.deleteById(1L));

        employeeRepository.findAll()
                .forEach(System.out::println);


        var leave = Leave.builder()
                        .employeeId(3L)
                        .startDateTime(LocalDateTime.of(2025, 10, 27, 9, 0))
                        .endDateTime(LocalDateTime.of(2025, 10, 27, 12, 0))
                        .leaveType(LeaveType.HOURLY)
                        .leaveStatus(LeaveStatus.PENDING)
                        .requestDateTime(LocalDateTime.now());
//                        .build();

//        leaveRepository.save(leave.build());
//
//        System.out.println(
//                leaveRepository.update(leave.id(3L).build()));
        
//        leaveRepository.deleteById(2L);
        
        leaveRepository.findAll()
                .forEach(System.out::println);
    }
}
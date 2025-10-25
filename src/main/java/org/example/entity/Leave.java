package org.example.entity;

import lombok.*;
import org.example.entity.enumeration.LeaveStatus;
import org.example.entity.enumeration.LeaveType;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class Leave {

    private Long id;
    private Long employeeId;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private LeaveType leaveType;
    private LeaveStatus leaveStatus;
    private String reason;
    private LocalDateTime requestDateTime;
}

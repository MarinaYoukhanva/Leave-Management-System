package org.example.entity;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class Employee {

    private Long id;
    private String firstname;
    private String lastname;
    private String username;
    private String password;
}

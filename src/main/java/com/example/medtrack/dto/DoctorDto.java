package com.example.medtrack.dto;

import lombok.Data;

@Data
public class DoctorDto {
    private String firstName;
    private String lastName;
    private Integer totalPatients;
}
package com.example.medtrack.dto;

import lombok.Data;

import java.util.List;

@Data
public class PatientResponseDto {
    private String firstName;
    private String lastName;
    private List<VisitResponseDto> lastVisits;
}
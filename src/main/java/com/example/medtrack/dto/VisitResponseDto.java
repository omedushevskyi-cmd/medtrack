package com.example.medtrack.dto;

import lombok.Data;

@Data
public class VisitResponseDto {
    private String start;
    private String end;
    private DoctorDto doctor;
}
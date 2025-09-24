package com.example.medtrack.dto;

import lombok.Data;

@Data
public class VisitRequestDto {
    private String start;
    private String end;
    private Long patientId;
    private Long doctorId;
}
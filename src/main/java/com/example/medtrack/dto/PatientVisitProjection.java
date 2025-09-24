package com.example.medtrack.dto;

import java.time.Instant;

public interface PatientVisitProjection {
    Long getPatientId();

    String getPatientFirstName();

    String getPatientLastName();

    Instant getVisitStart();

    Instant getVisitEnd();

    String getDoctorFirstName();

    String getDoctorLastName();

    String getDoctorTimezone();

    Integer getTotalPatients();

    Long getTotalCount();
}
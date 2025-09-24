package com.example.medtrack.service;


import com.example.medtrack.dto.VisitRequestDto;
import com.example.medtrack.entity.Doctor;
import com.example.medtrack.entity.Patient;
import com.example.medtrack.entity.Visit;
import com.example.medtrack.repository.DoctorRepository;
import com.example.medtrack.repository.PatientRepository;
import com.example.medtrack.repository.VisitRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class VisitService {

    private final VisitRepository visitRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    public VisitService(VisitRepository visitRepository, DoctorRepository doctorRepository, PatientRepository patientRepository) {
        this.visitRepository = visitRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public Visit createVisit(VisitRequestDto request) {
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new EntityNotFoundException("Doctor not found"));
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new EntityNotFoundException("Patient not found"));

        ZonedDateTime zonedStart = ZonedDateTime.parse(request.getStart(), FORMATTER);
        ZonedDateTime zonedEnd = ZonedDateTime.parse(request.getEnd(), FORMATTER);

        Instant startUtc = zonedStart.toInstant();
        Instant endUtc = zonedEnd.toInstant();

        if (visitRepository.existsByDoctorAndTimeRange(doctor.getId(), startUtc, endUtc)) {
            throw new IllegalArgumentException("Doctor is not available at this time.");
        }

        Visit newVisit = new Visit();
        newVisit.setPatient(patient);
        newVisit.setDoctor(doctor);
        newVisit.setStartUtc(startUtc);
        newVisit.setEndUtc(endUtc);

        return visitRepository.save(newVisit);
    }
}
package com.example.medtrack.service;

import com.example.medtrack.dto.*;
import com.example.medtrack.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Transactional(readOnly = true)
    public PatientListResponse getPatientsWithVisits(String search, List<Long> doctorIds, int page, int size) {
        boolean hasDoctorIds = doctorIds != null && !doctorIds.isEmpty();

        long totalCount = patientRepository.countFilteredPatients(search, doctorIds, hasDoctorIds);

        if (totalCount == 0) {
            return new PatientListResponse(Collections.emptyList(), 0L);
        }

        int offset = page * size;
        List<PatientVisitProjection> results = patientRepository.findPatientsWithVisitsOptimized(
                search,
                doctorIds,
                hasDoctorIds,
                size,
                offset
        );

        Map<Long, PatientResponseDto> patientMap = new LinkedHashMap<>();

        for (PatientVisitProjection row : results) {
            PatientResponseDto patientDto = patientMap.computeIfAbsent(row.getPatientId(), id -> {
                PatientResponseDto dto = new PatientResponseDto();
                dto.setFirstName(row.getPatientFirstName());
                dto.setLastName(row.getPatientLastName());
                dto.setLastVisits(new ArrayList<>());
                return dto;
            });

            patientDto.getLastVisits().add(mapToVisitResponseDto(row));
        }

        return new PatientListResponse(new ArrayList<>(patientMap.values()), totalCount);
    }

    private VisitResponseDto mapToVisitResponseDto(PatientVisitProjection projection) {
        ZoneId doctorZoneId;
        try {
            doctorZoneId = projection.getDoctorTimezone() != null && !projection.getDoctorTimezone().isBlank()
                    ? ZoneId.of(projection.getDoctorTimezone())
                    : ZoneOffset.UTC;
        } catch (Exception e) {
            doctorZoneId = ZoneOffset.UTC;
        }

        ZonedDateTime zonedStart = projection.getVisitStart().atZone(ZoneOffset.UTC).withZoneSameInstant(doctorZoneId);
        ZonedDateTime zonedEnd = projection.getVisitEnd().atZone(ZoneOffset.UTC).withZoneSameInstant(doctorZoneId);

        VisitResponseDto visitDto = new VisitResponseDto();
        visitDto.setStart(zonedStart.format(FORMATTER));
        visitDto.setEnd(zonedEnd.format(FORMATTER));

        DoctorDto doctorDto = new DoctorDto();
        doctorDto.setFirstName(projection.getDoctorFirstName());
        doctorDto.setLastName(projection.getDoctorLastName());
        doctorDto.setTotalPatients(
                Optional.ofNullable(projection.getTotalPatients()).orElse(0)
        );

        visitDto.setDoctor(doctorDto);
        return visitDto;
    }
}

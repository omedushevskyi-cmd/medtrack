package com.example.medtrack.controller;

import com.example.medtrack.dto.PatientListResponse;
import com.example.medtrack.dto.VisitRequestDto;
import com.example.medtrack.service.PatientService;
import com.example.medtrack.service.VisitService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class PatientVisitController {

    private final VisitService visitService;
    private final PatientService patientService;

    public PatientVisitController(VisitService visitService, PatientService patientService) {
        this.visitService = visitService;
        this.patientService = patientService;
    }

    @PostMapping("/visits")
    public ResponseEntity<?> createVisit(@RequestBody VisitRequestDto request) {
        try {
            visitService.createVisit(request);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (IllegalArgumentException | jakarta.persistence.EntityNotFoundException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/patients")
    public ResponseEntity<PatientListResponse> getPatients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String doctorIds) {

        List<Long> doctorIdList = null;
        if (doctorIds != null && !doctorIds.isEmpty()) {
            doctorIdList = Arrays.stream(doctorIds.split(","))
                    .map(Long::valueOf)
                    .collect(Collectors.toList());
        }

        PatientListResponse response = patientService.getPatientsWithVisits(search, doctorIdList, page, size);
        return ResponseEntity.ok(response);
    }
}
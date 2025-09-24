package com.example.medtrack.repository;

import com.example.medtrack.dto.PatientVisitProjection;
import com.example.medtrack.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {


    @Query(value = """
            WITH FilteredPatientIds AS (
                SELECT DISTINCT p.id
                FROM patients p
                LEFT JOIN visits v ON p.id = v.patient_id
                WHERE
                    (:search IS NULL OR p.first_name LIKE CONCAT('%', :search, '%') OR p.last_name LIKE CONCAT('%', :search, '%'))
                    AND
                    (:hasDoctorIds = false OR v.doctor_id IN (:doctorIds))
            ),
            PaginatedPatientIds AS (
                SELECT id
                FROM FilteredPatientIds
                ORDER BY id 
                LIMIT :size OFFSET :offset
            ),
            LatestVisits AS (
                SELECT
                    v.patient_id,
                    v.doctor_id,
                    v.start_utc,
                    v.end_utc,
                    ROW_NUMBER() OVER(PARTITION BY v.patient_id, v.doctor_id ORDER BY v.start_utc DESC) AS rn
                FROM visits v
                WHERE v.patient_id IN (SELECT id FROM PaginatedPatientIds)
            ),
            DoctorPatientCounts AS (
                SELECT
                    doctor_id,
                    COUNT(DISTINCT patient_id) AS total_patients
                FROM visits
                GROUP BY doctor_id
            )
            SELECT
                p.id AS patientId,
                p.first_name AS patientFirstName,
                p.last_name AS patientLastName,
                lv.start_utc AS visitStart,
                lv.end_utc AS visitEnd,
                d.first_name AS doctorFirstName,
                d.last_name AS doctorLastName,
                d.timezone AS doctorTimezone,
                dpc.total_patients AS totalPatients
            FROM LatestVisits lv
            JOIN patients p ON lv.patient_id = p.id
            JOIN doctors d ON lv.doctor_id = d.id
            LEFT JOIN DoctorPatientCounts dpc ON lv.doctor_id = dpc.doctor_id
            WHERE lv.rn = 1
            ORDER BY p.id, lv.start_utc DESC;
            """, nativeQuery = true)
    List<PatientVisitProjection> findPatientsWithVisitsOptimized(
            @Param("search") String search,
            @Param("doctorIds") List<Long> doctorIds,
            @Param("hasDoctorIds") boolean hasDoctorIds,
            @Param("size") int size,
            @Param("offset") int offset
    );

    @Query(value = """
            SELECT COUNT(DISTINCT p.id)
            FROM patients p
            LEFT JOIN visits v ON p.id = v.patient_id
            WHERE
                (:search IS NULL OR p.first_name LIKE CONCAT('%', :search, '%') OR p.last_name LIKE CONCAT('%', :search, '%'))
                AND
                (:hasDoctorIds = false OR v.doctor_id IN (:doctorIds))
            """, nativeQuery = true)
    long countFilteredPatients(
            @Param("search") String search,
            @Param("doctorIds") List<Long> doctorIds,
            @Param("hasDoctorIds") boolean hasDoctorIds
    );
}

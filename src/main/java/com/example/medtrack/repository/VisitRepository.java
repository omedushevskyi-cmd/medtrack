package com.example.medtrack.repository;


import com.example.medtrack.entity.Visit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;

@Repository
public interface VisitRepository extends JpaRepository<Visit, Long> {

    @Query("SELECT COUNT(v) > 0 FROM Visit v " +
            "WHERE v.doctor.id = :doctorId AND " +
            "v.startUtc < :end AND v.endUtc > :start")
    boolean existsByDoctorAndTimeRange(@Param("doctorId") Long doctorId,
                                       @Param("start") Instant start,
                                       @Param("end") Instant end);
}
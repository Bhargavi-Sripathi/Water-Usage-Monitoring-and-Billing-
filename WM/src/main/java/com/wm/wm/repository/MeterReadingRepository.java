package com.wm.wm.repository;

import com.wm.wm.entity.MeterReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MeterReadingRepository
        extends JpaRepository<MeterReading, Long> {

    // =====================================================
    // COMMUNITY-WISE READING HISTORY
    // =====================================================

    List<MeterReading>
    findByResidentCommunityIdOrderByReadingDateDesc(
            Long communityId
    );


    // =====================================================
    // PREVIOUS READING - COMMUNITY WISE
    // =====================================================

    Optional<MeterReading>
    findTopByMeterNumberAndResidentCommunityIdOrderByReadingDateDesc(
            String meterNumber,
            Long communityId
    );


    // =====================================================
    // DUPLICATE READING CHECK - COMMUNITY WISE
    // =====================================================

    boolean existsByMeterNumberAndResidentCommunityIdAndReadingDate(
            String meterNumber,
            Long communityId,
            LocalDate readingDate
    );


    // =====================================================
    // RESIDENT-WISE READINGS
    // =====================================================

    List<MeterReading>
            findByResidentIdOrderByReadingDateDescIdDesc(
            Long residentId
    );


    List<MeterReading> findByResidentIdAndReadingDateBetweenOrderByReadingDateDesc(
            Long residentId,
            LocalDate startDate,
            LocalDate endDate
    );

    List<MeterReading>
    findByResidentIdAndReadingDateBetweenOrderByReadingDateDescIdDesc(
            Long residentId,
            LocalDate startDate,
            LocalDate endDate
    );
    // =====================================================
    // DELETE RESIDENT READINGS
    // =====================================================

    void deleteByResidentId(Long residentId);
    @Query("""
    SELECT
        YEAR(m.readingDate),
        MONTH(m.readingDate),
        COALESCE(SUM(m.monthlyUsage), 0)
    FROM MeterReading m
    GROUP BY YEAR(m.readingDate), MONTH(m.readingDate)
    ORDER BY YEAR(m.readingDate), MONTH(m.readingDate)
""")
    List<Object[]> getPlatformMonthlyUsage();

    long countByResidentCommunityId(Long communityId);


}
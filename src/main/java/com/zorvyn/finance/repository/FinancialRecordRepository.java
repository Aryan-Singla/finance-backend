package com.zorvyn.finance.repository;

import com.zorvyn.finance.model.FinancialRecord;
import com.zorvyn.finance.model.RecordType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    // Find by id, excluding soft-deleted
    Optional<FinancialRecord> findByIdAndDeletedAtIsNull(Long id);

    // Filtered listing with pagination, excluding soft-deleted
    @Query("""
        SELECT r FROM FinancialRecord r
        WHERE r.deletedAt IS NULL
          AND (:type IS NULL OR r.type = :type)
          AND (:category IS NULL OR LOWER(r.category) = LOWER(:category))
          AND (:dateFrom IS NULL OR r.date >= :dateFrom)
          AND (:dateTo IS NULL OR r.date <= :dateTo)
          AND (:search IS NULL OR LOWER(r.notes) LIKE LOWER(CONCAT('%', :search, '%'))
                               OR LOWER(r.category) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<FinancialRecord> findAllFiltered(
            @Param("type") RecordType type,
            @Param("category") String category,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo,
            @Param("search") String search,
            Pageable pageable
    );

    // Dashboard: sum by type (excluding soft-deleted)
    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.deletedAt IS NULL AND r.type = :type")
    BigDecimal sumByType(@Param("type") RecordType type);

    // Dashboard: category-wise totals
    @Query("SELECT r.category, r.type, SUM(r.amount) FROM FinancialRecord r WHERE r.deletedAt IS NULL GROUP BY r.category, r.type ORDER BY r.category")
    List<Object[]> findCategoryTotals();

    // Dashboard: monthly trends
    @Query(value = """
        SELECT FORMATDATETIME(r.date, 'yyyy-MM') as month,
               r.type,
               SUM(r.amount) as total
        FROM financial_records r
        WHERE r.deleted_at IS NULL
        GROUP BY FORMATDATETIME(r.date, 'yyyy-MM'), r.type
        ORDER BY month
        """, nativeQuery = true)
    List<Object[]> findMonthlyTrends();

    // Dashboard: recent activity
    @Query("SELECT r FROM FinancialRecord r WHERE r.deletedAt IS NULL ORDER BY r.date DESC, r.createdAt DESC")
    List<FinancialRecord> findRecentActivity(Pageable pageable);
}

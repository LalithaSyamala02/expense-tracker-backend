package com.household.expense_tracker.reports;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExpenseReportRepository extends JpaRepository<ExpenseReportEntity,Long> {
    Optional<ExpenseReportEntity> findByUserIdAndCategoryAndMonthAndYear(Long userId,String category,Integer month,Integer year);
}

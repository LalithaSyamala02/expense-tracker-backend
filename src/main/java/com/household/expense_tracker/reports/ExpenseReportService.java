package com.household.expense_tracker.reports;


import com.household.expense_tracker.event.ExpenseEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class ExpenseReportService {

    private final ExpenseReportRepository expenseReportRepository;
    private final ProcessedKafkaEventRepository processedKafkaEventRepository;

    public ExpenseReportService(ExpenseReportRepository expenseReportRepository, ProcessedKafkaEventRepository processedKafkaEventRepository) {
        this.expenseReportRepository = expenseReportRepository;
        this.processedKafkaEventRepository = processedKafkaEventRepository;
    }

    @Transactional //used transactional becoz both operations should be success/failure (save in reportsTable and processedEventTable)
    public void updateExpenseReport(ExpenseEvent event) {

        int month = event.getOccurredAt().getMonthValue();
        int year = event.getOccurredAt().getYear();

        // Check whether this event was already processed
        if (processedKafkaEventRepository.existsByEventId(event.getEventId())) {
            System.out.println("Duplicate event ignored: " + event.getEventId());
            return;
        }

        ExpenseReportEntity report = expenseReportRepository
                .findByUserIdAndCategoryAndMonthAndYear(
                        event.getUserId(),
                        event.getCategory(),
                        month,
                        year
                )
                .orElseGet(() -> {
                    ExpenseReportEntity newReport = new ExpenseReportEntity();

                    newReport.setUserId(event.getUserId());
                    newReport.setCategory(event.getCategory());
                    newReport.setMonth(month);
                    newReport.setYear(year);
                    newReport.setTotalAmount(BigDecimal.ZERO);
                    newReport.setExpenseCount(0L);

                    return newReport;
                });

        report.setTotalAmount(report.getTotalAmount().add(event.getAmount()));

        report.setExpenseCount(report.getExpenseCount() + 1);

        expenseReportRepository.save(report);

        //save in processed events table
        processedKafkaEventRepository.save(new ProcessedKafkaEvent(event.getEventId()));
    }

    @Transactional
    public void handleExpenseUpdated(ExpenseEvent event) {

        // Check whether this event was already processed
        if (processedKafkaEventRepository.existsByEventId(event.getEventId())) {
            System.out.println("Duplicate event ignored: " + event.getEventId());
            return;
        }

        int oldMonth = event.getOldDate().getMonthValue();
        int oldYear = event.getOldDate().getYear();

        ExpenseReportEntity oldReport = expenseReportRepository
                .findByUserIdAndCategoryAndMonthAndYear(
                        event.getUserId(),
                        event.getOldCategory(),
                        oldMonth,
                        oldYear
                )
                .orElseThrow(() -> new RuntimeException("Old expense report not found"));

        //subtracting old amount if present
        oldReport.setTotalAmount(
                oldReport.getTotalAmount().subtract(event.getOldAmount())
        );
        oldReport.setExpenseCount(oldReport.getExpenseCount() - 1);


        int newMonth = event.getExpenseDate().getMonthValue();
        int newYear = event.getExpenseDate().getYear();

        ExpenseReportEntity newReport = expenseReportRepository
                .findByUserIdAndCategoryAndMonthAndYear(
                        event.getUserId(),
                        event.getCategory(),
                        newMonth,
                        newYear
                )
                .orElseGet(() -> {
                    ExpenseReportEntity report = new ExpenseReportEntity();

                    report.setUserId(event.getUserId());
                    report.setCategory(event.getCategory());
                    report.setMonth(newMonth);
                    report.setYear(newYear);
                    report.setTotalAmount(BigDecimal.ZERO);
                    report.setExpenseCount(0L);

                    return report;
                });
        //add new updated values to report
        newReport.setTotalAmount(
                newReport.getTotalAmount().add(event.getAmount())
        );
        newReport.setExpenseCount(newReport.getExpenseCount() + 1);

        // 6. Save reports
        expenseReportRepository.save(oldReport);
        expenseReportRepository.save(newReport);

        // 7. Mark event as processed
        processedKafkaEventRepository.save(new ProcessedKafkaEvent(event.getEventId()));

        System.out.println("Expense report updated successfully for Expense ID: "+ event.getExpenseId());

    }

    @Transactional
    public void handleExpenseDeleted(ExpenseEvent event) {

        // 1. Check duplicate event
        if (processedKafkaEventRepository.existsByEventId(event.getEventId())) {
            System.out.println("Duplicate delete event ignored: " + event.getEventId());
            return;
        }

        // 2. Find existing report
        int month = event.getOldDate().getMonthValue();
        int year = event.getOldDate().getYear();

        ExpenseReportEntity report = expenseReportRepository
                .findByUserIdAndCategoryAndMonthAndYear(
                        event.getUserId(),
                        event.getOldCategory(),
                        month,
                        year)
                .orElseThrow(() ->
                        new RuntimeException("Expense report not found"));

        // 3. Subtract deleted expense amount
        report.setTotalAmount(
                report.getTotalAmount().subtract(event.getOldAmount()));

        // 4. Decrease expense count
        report.setExpenseCount(report.getExpenseCount() - 1);

        // 5. Save updated report
        expenseReportRepository.save(report);

        // 6. Mark event as processed
        processedKafkaEventRepository.save(
                new ProcessedKafkaEvent(event.getEventId()));
    }
}


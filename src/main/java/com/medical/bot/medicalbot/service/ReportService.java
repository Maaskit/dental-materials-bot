package com.medical.bot.medicalbot.service;

import com.medical.bot.medicalbot.dto.MaterialReportResponse;
import com.medical.bot.medicalbot.dto.ProcedureStatisticsResponse;
import com.medical.bot.medicalbot.dto.StatisticsResponse;
import com.medical.bot.medicalbot.entity.ProcedureRecord;
import com.medical.bot.medicalbot.repository.MaterialUsageRepository;
import com.medical.bot.medicalbot.repository.ProcedureRecordRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final MaterialUsageRepository materialUsageRepository;
    private final ProcedureRecordRepository procedureRecordRepository;

    public ReportService(
            MaterialUsageRepository materialUsageRepository,
            ProcedureRecordRepository procedureRecordRepository
    ) {
        this.materialUsageRepository = materialUsageRepository;
        this.procedureRecordRepository = procedureRecordRepository;
    }

    @Transactional
    public List<MaterialReportResponse> getMonthlyReport(int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);

        LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime end = yearMonth.plusMonths(1).atDay(1).atStartOfDay();

        return materialUsageRepository.getMonthlyReport(start, end);
    }

    @Transactional
    public StatisticsResponse getStatistics(int year, int month) {
        YearMonth selectedMonth = YearMonth.of(year, month);
        YearMonth previousMonth = selectedMonth.minusMonths(1);

        LocalDateTime selectedStart = selectedMonth.atDay(1).atStartOfDay();
        LocalDateTime selectedEnd = selectedMonth.plusMonths(1)
                .atDay(1)
                .atStartOfDay();

        LocalDateTime previousStart = previousMonth.atDay(1).atStartOfDay();

        List<ProcedureRecord> allRecords = procedureRecordRepository.findAllByOrderByPerformedAtDesc();

        // Общая статистика за всё время
        long totalAppointments = allRecords.size();

        long uniquePatients = allRecords.stream()
                .map(ProcedureRecord::getPatientNumber)
                .distinct()
                .count();

        long hygieneCleanings = allRecords.stream()
                .filter(record -> isHygiene(record.getProcedure().getName()))
                .count();

        long cariesTreatments = allRecords.stream()
                .filter(record -> isCaries(record.getProcedure().getName()))
                .count();

        BigDecimal averagePerDay = calculateAveragePerDay(allRecords);

        // Записи за выбранный месяц
        List<ProcedureRecord> selectedRecords = allRecords.stream()
                .filter(record ->
                        !record.getPerformedAt().isBefore(selectedStart)
                                && record.getPerformedAt().isBefore(selectedEnd)
                )
                .toList();

        long selectedMonthAppointments = selectedRecords.size();

        // Записи за предыдущий месяц
        long previousMonthAppointments = allRecords.stream()
                .filter(record ->
                        !record.getPerformedAt().isBefore(previousStart)
                                && record.getPerformedAt().isBefore(selectedStart)
                )
                .count();

        // Разница между месяцами
        long monthDifference =
                selectedMonthAppointments - previousMonthAppointments;

        BigDecimal monthChangePercent = previousMonthAppointments == 0
                ? null
                : BigDecimal.valueOf(monthDifference)
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        BigDecimal.valueOf(previousMonthAppointments),
                        1,
                        RoundingMode.HALF_UP
                );

        // Распределение манипуляций за выбранный месяц
        Map<String, Long> countsByProcedure = selectedRecords.stream()
                .collect(Collectors.groupingBy(
                        record -> record.getProcedure().getName(),
                        Collectors.counting()
                ));

        List<ProcedureStatisticsResponse> distribution =
                countsByProcedure.entrySet().stream()
                        .map(entry -> new ProcedureStatisticsResponse(
                                entry.getKey(),
                                entry.getValue(),
                                BigDecimal.valueOf(entry.getValue())
                                        .multiply(BigDecimal.valueOf(100))
                                        .divide(
                                                BigDecimal.valueOf(selectedMonthAppointments),
                                                1,
                                                RoundingMode.HALF_UP
                                        )
                        ))
                        .sorted(
                                Comparator.comparingLong(
                                        ProcedureStatisticsResponse::count
                                ).reversed()
                        )
                        .toList();

        return new StatisticsResponse(
                totalAppointments,
                uniquePatients,
                hygieneCleanings,
                cariesTreatments,
                averagePerDay,
                selectedMonthAppointments,
                previousMonthAppointments,
                monthDifference,
                monthChangePercent,
                distribution
        );
    }

    // Среднее количество приёмов за календарный день
    // между первой и последней записью
    private BigDecimal calculateAveragePerDay(
            List<ProcedureRecord> records
    ) {
        if (records.isEmpty()) {
            return BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
        }

        LocalDate firstVisit = records.stream()
                .map(record -> record.getPerformedAt().toLocalDate())
                .min(LocalDate::compareTo)
                .orElseThrow();

        LocalDate lastVisit = records.stream()
                .map(record -> record.getPerformedAt().toLocalDate())
                .max(LocalDate::compareTo)
                .orElseThrow();

        long calendarDays =
                ChronoUnit.DAYS.between(firstVisit, lastVisit) + 1;

        return BigDecimal.valueOf(records.size())
                .divide(
                        BigDecimal.valueOf(calendarDays),
                        1,
                        RoundingMode.HALF_UP
                );
    }

    private boolean isHygiene(String procedureName) {
        String name = procedureName.toLowerCase(Locale.ROOT);
        return name.contains("гигиен") || name.contains("чистк");
    }

    private boolean isCaries(String procedureName) {
        return procedureName.toLowerCase(Locale.ROOT).contains("кариес");
    }
}

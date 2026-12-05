package com.medical.bot.medicalbot.service;

import com.medical.bot.medicalbot.dto.MaterialReportResponse;
import com.medical.bot.medicalbot.repository.MaterialUsageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
public class ReportService {

    private final MaterialUsageRepository materialUsageRepository;

    public ReportService(MaterialUsageRepository materialUsageRepository) {
        this.materialUsageRepository = materialUsageRepository;
    }

    @Transactional(readOnly = true)
    public List<MaterialReportResponse> getMonthlyReport(
            int year,
            int month
    ) {
        YearMonth yearMonth = YearMonth.of(year, month);

        LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime end = yearMonth.plusMonths(1)
                .atDay(1)
                .atStartOfDay();

        return materialUsageRepository.getMonthlyReport(start, end);
    }
}

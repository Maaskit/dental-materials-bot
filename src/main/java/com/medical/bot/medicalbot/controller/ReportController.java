package com.medical.bot.medicalbot.controller;

import com.medical.bot.medicalbot.dto.MaterialReportResponse;
import com.medical.bot.medicalbot.dto.StatisticsResponse;
import com.medical.bot.medicalbot.service.ReportService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/materials")
    public List<MaterialReportResponse> getMonthlyReport(
            @RequestParam int year,
            @RequestParam int month
    ) {
        return reportService.getMonthlyReport(year, month);
    }

    @GetMapping("/statistics")
    public StatisticsResponse getStatistics(
            @RequestParam int year,
            @RequestParam int month
    ) {
        return reportService.getStatistics(year, month);
    }
}


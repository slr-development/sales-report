package com.company.bfreport.controller;

import com.company.bfreport.dto.SalesPendingDTO;
import com.company.bfreport.dto.StockReportDTO;
import com.company.bfreport.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /* ---------- STOCK REPORT ---------- */
    @GetMapping("/stock")
    public List<StockReportDTO> getStockReport() {
        return reportService.getStockReport();
    }

    /* ---------- SALES PENDING REPORT ---------- */
    @GetMapping("/sales-pending")
    public List<SalesPendingDTO> getSalesPending(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate) {

        // ✅ Set default dates if not provided
        if (fromDate == null) {
            fromDate = LocalDate.now().withDayOfMonth(1); // First day of current month
        }
        if (toDate == null) {
            toDate = LocalDate.now(); // Current date
        }

        return reportService.getSalesPending(fromDate, toDate);
    }
}
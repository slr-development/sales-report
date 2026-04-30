package com.company.bfreport.controller;

import com.company.bfreport.dto.SalesDetailDTO;
import com.company.bfreport.service.SalesSummaryService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/sales-summary")
public class SalesSummaryController {

    private final SalesSummaryService service;

    public SalesSummaryController(SalesSummaryService service) {
        this.service = service;
    }

    // =====================================================
    // ✅ KPI API
    // =====================================================
    @GetMapping("/kpis")
    public ResponseEntity<Map<String, BigDecimal>> getKpis(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate) {

        // ✅ Safety: frontend called without dates
        if (fromDate == null || toDate == null) {
            Map<String, BigDecimal> empty = new HashMap<>();
            empty.put("todayQty", BigDecimal.ZERO);
            empty.put("yesterdayQty", BigDecimal.ZERO);
            empty.put("monthQty", BigDecimal.ZERO);
            return ResponseEntity.ok(empty);
        }

        // ✅ Normal flow
        return ResponseEntity.ok(
                service.getKpis(
                        java.sql.Date.valueOf(fromDate),
                        java.sql.Date.valueOf(toDate)
                )
        );
    }

    // =====================================================
    // ✅ DETAILS API
    // =====================================================
    @GetMapping("/details")
    public ResponseEntity<List<SalesDetailDTO>> getDetails(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate) {

        return ResponseEntity.ok(
                service.getDetails(
                        java.sql.Date.valueOf(fromDate),
                        java.sql.Date.valueOf(toDate)
                )
        );
    }
}
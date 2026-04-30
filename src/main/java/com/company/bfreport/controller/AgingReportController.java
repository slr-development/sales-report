package com.company.bfreport.controller;

import com.company.bfreport.dto.AgingReportDTO;
import com.company.bfreport.service.AgingReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@CrossOrigin
public class AgingReportController {

    private final AgingReportService service;

    @GetMapping("/aging")
    public List<AgingReportDTO> getAgingReport() {
        return service.getAgingReport();
    }
}
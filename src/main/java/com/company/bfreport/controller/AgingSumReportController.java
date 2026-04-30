package com.company.bfreport.controller;

import com.company.bfreport.dto.AgingSumReportDTO;
import com.company.bfreport.service.AgingSumReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@CrossOrigin
public class AgingSumReportController {

    private final AgingSumReportService service;

    @GetMapping("/agingsum")
    public List<AgingSumReportDTO> getAgingSumReport() {
        return service.getAgingSumReport();
    }
}
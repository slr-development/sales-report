package com.company.bfreport.service;

import com.company.bfreport.dto.AgingSumReportDTO;
import com.company.bfreport.repository.AgingSumReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AgingSumReportService {

    private final AgingSumReportRepository repository;

    public List<AgingSumReportDTO> getAgingSumReport() {
        return repository.getAgingSumReport();
    }
}
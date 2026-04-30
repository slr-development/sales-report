package com.company.bfreport.service;

import com.company.bfreport.dto.AgingReportDTO;
import com.company.bfreport.repository.AgingReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AgingReportService {

    private final AgingReportRepository repository;

    public List<AgingReportDTO> getAgingReport() {
        return repository.getAgingReport();
    }
}
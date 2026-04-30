package com.company.bfreport.service;

import com.company.bfreport.dto.SalesDetailDTO;
import com.company.bfreport.repository.SalesSummaryRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SalesSummaryService {

    private final SalesSummaryRepository repo;

    public SalesSummaryService(SalesSummaryRepository repo) {
        this.repo = repo;
    }

    public Map<String, BigDecimal> getKpis(Date fromDate, Date toDate) {

        Map<String, BigDecimal> map = new HashMap<>();

        // ✅ Today = To Date
        map.put("todayQty",
                repo.getTotalQty(toDate, toDate));

        // ✅ Yesterday = To Date - 1
        Date yesterday = Date.valueOf(toDate.toLocalDate().minusDays(1));
        map.put("yesterdayQty",
                repo.getTotalQty(yesterday, yesterday));

        // ✅ Month = First day of month → To Date
        Date monthStart =
                Date.valueOf(toDate.toLocalDate().withDayOfMonth(1));

        map.put("monthQty",
                repo.getTotalQty(monthStart, toDate));

        return map;
    }

    public List<SalesDetailDTO> getDetails(Date fromDate, Date toDate) {
        return repo.getSalesDetails(fromDate, toDate);
    }
}
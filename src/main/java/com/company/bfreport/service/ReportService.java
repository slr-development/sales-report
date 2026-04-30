package com.company.bfreport.service;

import com.company.bfreport.dto.SalesPendingDTO;
import com.company.bfreport.dto.StockReportDTO;
import com.company.bfreport.repository.SalesPendingRepository;
import com.company.bfreport.repository.StockReportRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final StockReportRepository stockRepo;
    private final SalesPendingRepository salesRepo;

    public ReportService(StockReportRepository stockRepo,
                         SalesPendingRepository salesRepo) {
        this.stockRepo = stockRepo;
        this.salesRepo = salesRepo;
    }

    /* ---------- STOCK REPORT ---------- */


    public List<StockReportDTO> getStockReport() {

        return stockRepo.fetchStockReport()
                .stream()
                .map(r -> new StockReportDTO(
                        (String) r[0],  // DIV_CODE
                        (String) r[1],  // CATG_NAME
                        (String) r[2],  // DIV_NAME
                        (String) r[3],  // ITEM_CODE
                        (String) r[4],  // ITEM_NAME
                        (String) r[5],  // UOM
                        getDouble(r[6]), // OPENING_QTY
                        getDouble(r[7]), // RECEIPT_QTY
                        getDouble(r[8]), // ISSUED_QTY
                        getDouble(r[9])  // CLOSING_QTY
                ))
                .collect(Collectors.toList());
    }

    /* ---------- SALES PENDING REPORT ---------- */

    public List<SalesPendingDTO> getSalesPending(LocalDate fromDate, LocalDate toDate) {

        return salesRepo.fetchSalesPending(fromDate, toDate)
                .stream()
                .map(r -> new SalesPendingDTO(
                        (String) r[0],   // divCode
                        (String) r[1],   // itemCategory
                        (String) r[2],   // categoryName
                        (String) r[3],   // customerCode
                        (String) r[4],   // customerName
                        (String) r[5],   // destination
                        (String) r[6],   // orderNo ✅ FIX
                        (String) r[7],   // orderDate ✅ FIX
                        (String) r[8],   // approvedDate
                        (String) r[9],   // itemCode
                        (String) r[10],  // itemName
                        (String) r[11],  // uom
                        (String) r[12],  // orderStatus
                        getDouble(r[13]), // orderQty
                        getDouble(r[14]), // orderValue
                        getDouble(r[15]), // executedLsQty ✅ FIX
                        getDouble(r[16]), // executedInQty ✅ FIX
                        getDouble(r[17]), // balanceLsQty
                        getDouble(r[18]), // balanceInQty
                        getDouble(r[19])  // cancelledQty
                ))
                .collect(Collectors.toList());
    }


    /* ---------- NULL SAFE NUMBER CONVERSION ---------- */

    private double getDouble(Object value) {
        return value == null ? 0.0 : ((Number) value).doubleValue();
    }
}

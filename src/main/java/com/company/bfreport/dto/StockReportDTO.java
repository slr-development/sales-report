package com.company.bfreport.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockReportDTO {

    private String divCode;
    private String categoryName;
    private String divName;
    private String itemCode;
    private String itemName;
    private String uom;

    private Double openingQty;
    private Double receiptQty;
    private Double issuedQty;
    private Double closingQty;
}

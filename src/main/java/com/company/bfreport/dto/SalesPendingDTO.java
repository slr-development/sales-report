package com.company.bfreport.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SalesPendingDTO {
    private String divCode;
    private String itemCategory;
    private String categoryName;
    private String customerCode;
    private String customerName;
    private String destination;
    private String orderNo;
    private String orderDate;
    private String approvedDate;
    private String itemCode;
    private String itemName;
    private String uom;
    private String orderStatus;
    private Double orderQty;
    private Double orderValue;
    private Double executedLsQty;
    private Double executedInQty;
    private Double balanceLsQty;
    private Double balanceInQty;
    private Double cancelledQty;
}
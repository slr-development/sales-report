package com.company.bfreport.dto;

import java.math.BigDecimal;

public class SalesKpiDTO {

    private String label;
    private BigDecimal totalQty;

    public SalesKpiDTO(String label, BigDecimal totalQty) {
        this.label = label;
        this.totalQty = totalQty;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getTotalQty() {
        return totalQty;
    }
}
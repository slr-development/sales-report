package com.company.bfreport.dto;

import java.math.BigDecimal;

public class SalesDetailDTO {

    private String customerCode;
    private String customerName;
    private String invoiceNo;
    private String invoiceDate;
    private String itemCode;
    private String itemName;
    private String uom;
    private BigDecimal qty;

    public SalesDetailDTO(
            String customerCode,
            String customerName,
            String invoiceNo,
            String invoiceDate,
            String itemCode,
            String itemName,
            String uom,
            BigDecimal qty) {

        this.customerCode = customerCode;
        this.customerName = customerName;
        this.invoiceNo = invoiceNo;
        this.invoiceDate = invoiceDate;
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.uom = uom;
        this.qty = qty;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public String getInvoiceDate() {
        return invoiceDate;
    }

    public String getItemCode() {
        return itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public String getUom() {
        return uom;
    }

    public BigDecimal getQty() {
        return qty;
    }
}
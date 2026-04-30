package com.company.bfreport.dto;

import lombok.Data;

@Data
public class AgingSumReportDTO {

    private String accountSchedule;
    private String customerCode;
    private String divCode;

    private String customerName;
    private String agentCode;
    private String agentName;

    private Double ledgerBalance;

    private Double dueAmount;       // ? NEW
    private Double notDueAmount;    // ? NEW

    private Double days0To10;
    private Double days11To20;
    private Double days21To30;
    private Double days31Above;
}
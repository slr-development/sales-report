package com.company.bfreport.dto;

import lombok.Data;

@Data
public class AgingReportDTO {

    private String accountSchedule;
    private String customerCode;
    private String divCode;

    private String customerName;
    private String agentCode;
    private String agentName;

    private String vrno;
    private String vrdate;
    private String dueDate;

    private String creditDays;
    private String overDueDays;

    private Double ledgerBalance;
    private Double creditBal;
    private Double debitBal;

    private Double days0To10;
    private Double days11To20;
    private Double days21To30;
    private Double days31Above;
}
package com.company.bfreport.repository;

import com.company.bfreport.dto.AgingSumReportDTO;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AgingSumReportRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public List<AgingSumReportDTO> getAgingSumReport() {

        String sql =
                "SELECT " +
                        " NVL(ACC_SCH, 'N.A.') AS ACC_SCH, " +                 // 0
                        " NVL(ACC_CODE, 'N.A.') AS ACC_CODE, " +               // 1
                        " NVL(DIV_CODE, 'N.A.') AS DIV_CODE, " +               // 2
                        " RPAD(NVL(ACC_NAME, ' '), 50, ' ') AS ACC_NAME, " +   // 3
                        " RPAD(NVL(BROKER_CODE, ' '), 10, ' ') AS BROKER_CODE, " + // 4
                        " RPAD(NVL(REPLACE(LHS_UTILITY.GET_NAME('ACC_CODE', BROKER_CODE), ',', ''), ' '), 50, ' ') AS BROKER_NAME, " + // 5

                        /* Ledger Balance */
                        " SUM(UN_ALLOC_DR) - SUM(UN_ALLOC_CR) AS LEDGER_BAL, " + // 6

                        /* ✅ DUE AMOUNT (OVERDUE) */
                        " SUM(CASE " +
                        "     WHEN TRUNC(DUEDATE) < TRUNC(SYSDATE) " +
                        "     THEN NVL(DRAMT, 0) - NVL(DR_ALLOC_AMT, 0) " +
                        "     ELSE 0 END) AS DUE_AMOUNT, "                        +                    // 7

                        /* ✅ NOT DUE AMOUNT (NOT YET DUE) */
                        " SUM(CASE " +
                        "     WHEN TRUNC(DUEDATE) >= TRUNC(SYSDATE) " +
                        "     THEN NVL(DRAMT, 0) - NVL(DR_ALLOC_AMT, 0) " +
                        "     ELSE 0 END) AS NOT_DUE_AMOUNT, " +                // 8

                        /* Aging Buckets */
                        " SUM(CASE WHEN GREATEST(FLOOR(SYSDATE - DUEDATE), 0) BETWEEN 1 AND 10 " +
                        " THEN NVL(DRAMT,0) - NVL(DR_ALLOC_AMT,0) ELSE 0 END), " +

                        " SUM(CASE WHEN GREATEST(FLOOR(SYSDATE - DUEDATE), 0) BETWEEN 11 AND 20 " +
                        " THEN NVL(DRAMT,0) - NVL(DR_ALLOC_AMT,0) ELSE 0 END), " +

                        " SUM(CASE WHEN GREATEST(FLOOR(SYSDATE - DUEDATE), 0) BETWEEN 21 AND 30 " +
                        " THEN NVL(DRAMT,0) - NVL(DR_ALLOC_AMT,0) ELSE 0 END), " +

                        " SUM(CASE WHEN GREATEST(FLOOR(SYSDATE - DUEDATE), 0) >= 31 " +
                        " THEN NVL(DRAMT,0) - NVL(DR_ALLOC_AMT,0) ELSE 0 END) " +

                        "FROM VIEW_BILLAGE_TRAN_DR_SLR " +
                        "WHERE ENTITY_CODE = 'SM' " +
                        "AND (NVL(UN_ALLOC_DR, 0) > 0 OR NVL(UN_ALLOC_CR, 0) > 0) " +
                        "AND DIV_CODE IN ('BF', 'B2') " +
                        "AND ACC_SCH = 'D' " +

                        "GROUP BY " +
                        " ACC_SCH, ACC_CODE, DIV_CODE, " +
                        " RPAD(NVL(ACC_NAME, ' '), 50, ' '), " +
                        " RPAD(NVL(BROKER_CODE, ' '), 10, ' '), " +
                        " RPAD(NVL(REPLACE(LHS_UTILITY.GET_NAME('ACC_CODE', BROKER_CODE), ',', ''), ' '), 50, ' ') " +

                        "ORDER BY ACC_CODE";

        List<Object[]> rows = entityManager.createNativeQuery(sql).getResultList();
        List<AgingSumReportDTO> list = new ArrayList<>();

        for (Object[] r : rows) {

            AgingSumReportDTO dto = new AgingSumReportDTO();

            dto.setAccountSchedule((String) r[0]);
            dto.setCustomerCode((String) r[1]);
            dto.setDivCode((String) r[2]);

            dto.setCustomerName((String) r[3]);
            dto.setAgentCode((String) r[4]);
            dto.setAgentName((String) r[5]);

            dto.setLedgerBalance(getDouble(r[6]));
            dto.setDueAmount(getDouble(r[7]));
            dto.setNotDueAmount(getDouble(r[8]));

            dto.setDays0To10(getDouble(r[9]));
            dto.setDays11To20(getDouble(r[10]));
            dto.setDays21To30(getDouble(r[11]));
            dto.setDays31Above(getDouble(r[12]));

            list.add(dto);
        }

        return list;
    }

    private Double getDouble(Object val) {
        return val == null ? 0.0 : ((Number) val).doubleValue();
    }
}

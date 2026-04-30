package com.company.bfreport.repository;

import com.company.bfreport.dto.AgingReportDTO;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AgingReportRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public List<AgingReportDTO> getAgingReport() {

        String sql = "SELECT " +
                " NVL(ACC_SCH, 'N.A.'), " +
                " NVL(ACC_CODE, 'N.A.'), " +
                " NVL(DIV_CODE, 'N.A.'), " +

                " RPAD(NVL(ACC_NAME, ' '), 50, ' '), " +
                " RPAD(NVL(BROKER_CODE, ' '), 10, ' '), " +

                " RPAD(NVL(REPLACE(LHS_UTILITY.GET_NAME('ACC_CODE', BROKER_CODE), ',', ''), ' '), 50, ' '), " +

                " RPAD(NVL(DECODE(VRNO, 'OB13Y-00000', PARTYBILLNO, VRNO), ' '), 11, ' '), " +
                " RPAD(NVL(TO_CHAR(VRDATE, 'DD-MON-YYYY'), ' '), 11, ' '), " +
                " RPAD(NVL(TO_CHAR(DUEDATE, 'DD-MON-YYYY'), ' '), 11, ' '), " +

                " RPAD(NVL(TO_CHAR(DUEDATE - VRDATE), ' '), 3, ' '), " +
                " RPAD(NVL(TO_CHAR(FLOOR(SYSDATE - DUEDATE)), ' '), 5, ' '), " +

                " SUM(UN_ALLOC_DR) - SUM(UN_ALLOC_CR), " +
                " SUM(UN_ALLOC_CR), " +
                " SUM(UN_ALLOC_DR), " +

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
                "AND ITEM_CATG = 'FPIG' " +
                "AND (NVL(UN_ALLOC_DR, 0) > 0 OR NVL(UN_ALLOC_CR, 0) > 0) " +
                "AND DIV_CODE IN ('BF','B2') " +
                "AND ACC_SCH = 'D' " +

                "GROUP BY ACC_SCH, ACC_CODE, DIV_CODE, " +
                " RPAD(NVL(ACC_NAME, ' '), 50, ' '), " +
                " RPAD(NVL(BROKER_CODE, ' '), 10, ' '), " +
                " RPAD(NVL(REPLACE(LHS_UTILITY.GET_NAME('ACC_CODE', BROKER_CODE), ',', ''), ' '), 50, ' '), " +
                " RPAD(NVL(DECODE(VRNO, 'OB13Y-00000', PARTYBILLNO, VRNO), ' '), 11, ' '), " +
                " RPAD(NVL(TO_CHAR(VRDATE, 'DD-MON-YYYY'), ' '), 11, ' '), " +
                " RPAD(NVL(TO_CHAR(DUEDATE, 'DD-MON-YYYY'), ' '), 11, ' '), " +
                " RPAD(NVL(TO_CHAR(DUEDATE - VRDATE), ' '), 3, ' '), " +
                " RPAD(NVL(TO_CHAR(FLOOR(SYSDATE - DUEDATE)), ' '), 5, ' ') " +

                "ORDER BY ACC_CODE";

        List<Object[]> rows = entityManager.createNativeQuery(sql).getResultList();

        List<AgingReportDTO> list = new ArrayList<>();

        for (Object[] r : rows) {

            AgingReportDTO dto = new AgingReportDTO();

            dto.setAccountSchedule((String) r[0]);
            dto.setCustomerCode((String) r[1]);
            dto.setDivCode((String) r[2]);

            dto.setCustomerName((String) r[3]);
            dto.setAgentCode((String) r[4]);
            dto.setAgentName((String) r[5]);

            dto.setVrno((String) r[6]);
            dto.setVrdate((String) r[7]);
            dto.setDueDate((String) r[8]);

            dto.setCreditDays((String) r[9]);
            dto.setOverDueDays((String) r[10]);

            dto.setLedgerBalance(getDouble(r[11]));
            dto.setCreditBal(getDouble(r[12]));
            dto.setDebitBal(getDouble(r[13]));

            dto.setDays0To10(getDouble(r[14]));
            dto.setDays11To20(getDouble(r[15]));
            dto.setDays21To30(getDouble(r[16]));
            dto.setDays31Above(getDouble(r[17]));

            list.add(dto);
        }

        return list;
    }

    private Double getDouble(Object val) {
        return val == null ? 0.0 : ((Number) val).doubleValue();
    }
}
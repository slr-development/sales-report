package com.company.bfreport.repository;

import com.company.bfreport.dto.SalesDetailDTO;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

@Repository
public class SalesSummaryRepository {

    @PersistenceContext
    private EntityManager em;

    // =====================================================
    // ✅ KPI : TOTAL SALES QUANTITY
    // =====================================================
    public BigDecimal getTotalQty(Date fromDate, Date toDate) {

        String sql =
                "SELECT NVL(SUM(NVL(QTYISSUED,0)),0) " +
                        "FROM VIEW_ITEMTRAN_ENGINE " +
                        "WHERE VRDATE >= :fromDate " +
                        "AND VRDATE < :toDate + 1 " +
                        "AND INSTR('#S##P##M##Y##Q##0#', TCODE) <> 0 " +
                        "AND INSTR('#CBIL##IDTI##PSLIP##SALE##SRET##SUPS##WISTP#', TNATURE) <> 0 " +
                        "AND DIV_CODE IN ('B2','BF') " +
                        "AND ENTITY_CODE = 'SM' " +
                        "AND SUBSTR(VRNO,1,2) = 'SE' " +
                        "AND ITEM_CATG = 'FPIG'";

        return (BigDecimal) em.createNativeQuery(sql)
                .setParameter("fromDate", fromDate)
                .setParameter("toDate", toDate)
                .getSingleResult();
    }

    // =====================================================
    // ✅ DETAILS : SALES DETAILS WITH UOM
    // =====================================================
    public List<SalesDetailDTO> getSalesDetails(Date fromDate, Date toDate) {

        String sql =
                "SELECT " +
                        " NVL(ACC_CODE,'N.A.') AS CUSTOMER_CODE, " +
                        " REPLACE(LHS_UTILITY.GET_NAME('ACC_CODE',ACC_CODE),',','') AS CUSTOMER_NAME, " +
                        " LHS_UTILITY.GET_PAD_VRNO(VRNO) AS INVOICE_NO, " +
                        " TO_CHAR(VRDATE,'DD-MON-YYYY') AS INVOICE_DATE, " +
                        " ITEM_CODE, " +
                        " REPLACE(LHS_UTILITY.GET_NAME('ITEM_CODE',ITEM_CODE),',','') AS ITEM_NAME, " +
                        " UM AS UOM, " +
                        " SUM(NVL(QTYISSUED,0)) AS QTY " +
                        "FROM VIEW_ITEMTRAN_ENGINE " +
                        "WHERE VRDATE >= :fromDate " +
                        "AND VRDATE < :toDate + 1 " +
                        "AND INSTR('#S##P##M##Y##Q##0#', TCODE) <> 0 " +
                        "AND INSTR('#CBIL##IDTI##PSLIP##SALE##SRET##SUPS##WISTP#', TNATURE) <> 0 " +
                        "AND DIV_CODE IN ('B2','BF') " +
                        "AND ENTITY_CODE = 'SM' " +
                        "AND SUBSTR(VRNO,1,2) = 'SE' " +
                        "AND ITEM_CATG = 'FPIG' " +
                        "GROUP BY ACC_CODE, VRNO, VRDATE, ITEM_CODE, UM " +
                        "ORDER BY VRDATE, VRNO";

        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createNativeQuery(sql)
                .setParameter("fromDate", fromDate)
                .setParameter("toDate", toDate)
                .getResultList();

        List<SalesDetailDTO> result = new ArrayList<>();

        for (Object[] r : rows) {
            result.add(new SalesDetailDTO(
                    (String) r[0],      // customerCode
                    (String) r[1],      // customerName
                    (String) r[2],      // invoiceNo
                    (String) r[3],      // invoiceDate
                    (String) r[4],      // itemCode
                    (String) r[5],      // itemName
                    (String) r[6],      // uom ✅
                    (BigDecimal) r[7]   // qty ✅
            ));
        }

        return result;
    }
}
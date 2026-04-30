package com.company.bfreport.repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class SalesPendingRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public List<Object[]> fetchSalesPending(LocalDate fromDate, LocalDate toDate) {

        String sql =
                "SELECT NVL(DIV_CODE, 'N.A.') AS DIV_CODE, " +
                        "       ITEM_CATG, " +
                        "       LHS_UTILITY.GET_NAME('ITEM_CATG', ITEM_CATG) AS CATEGORY_NAME, " +
                        "       ACC_CODE, " +
                        "       REPLACE(LHS_UTILITY.GET_NAME('ACC_CODE', ACC_CODE), ',', '') AS CUSTOMER_NAME, " +
                        "       LHS_UTILITY.GET_NAME('AREA_CODE', TO_PLACE) AS DESTINATION, " +
                        "       LHS_UTILITY.GET_PAD_VRNO(VRNO) AS ORDER_NO, " +
                        "       TO_CHAR(VRDATE, 'DD-MON-YYYY') AS ORDER_DATE, " +
                        "       TO_CHAR(APPROVEDDATE, 'DD-MON-YYYY') AS APPROVED_DATE, " +
                        "       ITEM_CODE, " +
                        "       REPLACE(LHS_UTILITY.GET_NAME('ITEM_CODE', ITEM_CODE), ',', '') AS ITEM_NAME, " +
                        "       UM, " +
                        "       \"CASE\" AS ORDER_STATUS, " +

                        "       NVL(SUM(NVL(QTYORDER, 0)), 0) AS ORDER_QTY, " +
                        "       NVL(SUM(NVL(AFIELD1, 0)), 0) AS ORDER_VALUE, " +

                        "       NVL(SUM(NVL(LHS_MM.GET_ORDER_ADVICE_QTYEXECUTE(" +
                        "           ENTITY_CODE, TCODE, VRNO, AMENDNO, SLNO), 0)), 0) AS EXECUTE_LS_QTY, " +

                        "       NVL(SUM(NVL(LHS_MM.GET_ORDER_QTYEXECUTE(" +
                        "           ENTITY_CODE, TCODE, VRNO, AMENDNO, SLNO), 0)), 0) AS EXECUTE_IN_QTY, " +

                        "       SUM( NVL(QTYORDER, 0) " +
                        "           - NVL(QTYCANCELLED, 0) " +
                        "           - NVL(LHS_MM.GET_ORDER_ADVICE_QTYEXECUTE(" +
                        "               ENTITY_CODE, TCODE, VRNO, AMENDNO, SLNO), 0) " +
                        "       ) AS BAL_LS_QTY, " +

                        "       SUM( NVL(QTYORDER, 0) " +
                        "           - NVL(QTYCANCELLED, 0) " +
                        "           - NVL(LHS_MM.GET_ORDER_QTYEXECUTE(" +
                        "               ENTITY_CODE, TCODE, VRNO, AMENDNO, SLNO), 0) " +
                        "       ) AS BAL_IN_QTY, " +

                        "       NVL(SUM(NVL(QTYCANCELLED, 0)), 0) AS CANCELLED_QTY " +

                        "FROM VIEW_ORDER_ENGINE " +
                        "WHERE ENTITY_CODE = 'SM' " +
                        "  AND DIV_CODE IN ('BF','B2') " +
                        "  AND ITEM_CATG = 'FPIG' " +
                        "  AND \"CASE\" = 'OPEN' " +
                        "  AND TRUNC(VRDATE) BETWEEN :fromDate AND :toDate " +

                        "GROUP BY DIV_CODE, ITEM_CATG, ACC_CODE, TO_PLACE, " +
                        "         VRNO, VRDATE, APPROVEDDATE, ITEM_CODE, UM, \"CASE\"";
        return entityManager
                .createNativeQuery(sql)
                .setParameter("fromDate", fromDate)
                .setParameter("toDate", toDate)
                .getResultList();
    }
}

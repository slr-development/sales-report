package com.company.bfreport.repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class StockReportRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public List<Object[]> fetchStockReport() {

        String sql =
                "SELECT NVL(DIV_CODE, 'N.A.') AS DIV_CODE, " +
                        "       NVL(LHS_UTILITY.GET_NAME('ITEM_CATG', ITEM_CATG), 'N.A.') AS CATG_NAME, " +
                        "       LHS_UTILITY.GET_NAME('DIV_CODE', ENTITY_CODE || DIV_CODE) AS DIV_NAME, " +
                        "       ITEM_CODE, " +
                        "       REPLACE(LHS_UTILITY.GET_NAME('ITEM_CODE', ITEM_CODE), ',', '') AS ITEM_NAME, " +
                        "       UM, " +
                        "       NVL(SUM(YROPQTY), 0) AS OPENING_QTY, " +
                        "       NVL(SUM(QTYRECD), 0) AS RECEIPT_QTY, " +
                        "       NVL(SUM(QTYISSUED), 0) AS ISSUED_QTY, " +
                        "       NVL(SUM(YRCLQTY_ENGINE), 0) AS CLOSING_QTY " +
                        "FROM VIEW_ITEM_STOCK_ENGINE " +
                        "WHERE ENTITY_CODE = 'SM' " +
                        "  AND DIV_CODE IN ('BF', 'B2') " +
                        "  AND ITEM_CATG = 'FPIG' " +
                        "GROUP BY DIV_CODE, ITEM_CATG, ENTITY_CODE, ITEM_CODE, UM " +
                        "ORDER BY DIV_CODE";

        return entityManager
                .createNativeQuery(sql)
                .getResultList();
    }
}
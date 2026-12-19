package com.example.SmartRestaurant.repository.dashboard;

import com.example.SmartRestaurant.dto.projection.IngredientPredictionDTO;
import com.example.SmartRestaurant.dto.projection.IngredientTrainingDatasetDTO;
import com.example.SmartRestaurant.dto.response.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DashBoardRepositoryImplement implements DashBoardRepository {
    JdbcClient jdbc;

    @Override
    public RevenueResponse getDailySalesRevenue(Long shopId, LocalDate fromDate, LocalDate toDate) {
        String query = "SELECT\n" +
                "    s.id as shop_id,\n" +
                "    s.name as shop_name,\n" +
                "    COALESCE(SUM(\n" +
                "        CASE WHEN od.payment_method = 'CASH'\n" +
                "        THEN it.total_price ELSE 0 END\n" +
                "    ), 0) AS cash_revenue,\n" +
                "    COALESCE(SUM(\n" +
                "        CASE WHEN od.payment_method = 'BANKING'\n" +
                "        THEN it.total_price ELSE 0 END\n" +
                "    ), 0) AS banking_revenue\n" +
                "FROM tbl_shop s\n" +
                "LEFT JOIN tbl_area ar ON ar.shop_id = s.id\n" +
                "LEFT JOIN tbl_table tb ON tb.area_id = ar.id\n" +
                "LEFT JOIN tbl_order od\n" +
                "    ON od.table_id = tb.id\n" +
                "    AND od.paid_at >= :from\n" +
                "    AND od.paid_at < :to\n" +
                "    AND od.payment_method IN ('CASH', 'BANKING')\n" +
                "LEFT JOIN tbl_order_item it\n" +
                "    ON it.order_id = od.id\n" +
                "    AND it.status = 'ACTIVE'\n" +
                "WHERE s.id=:shopId";
        return jdbc.sql(query)
                .param("from", fromDate.atStartOfDay())
                .param("to", toDate.atStartOfDay())
                .param("shopId", shopId)
                .query((rs, rowNum) -> RevenueResponse.builder()
                        .shopId(rs.getLong("shop_id"))
                        .shopName(rs.getString("shop_name"))
                        .cashRevenue(rs.getBigDecimal("cash_revenue"))
                        .bankingRevenue(rs.getBigDecimal("banking_revenue"))
                        .fromDate(fromDate)
                        .toDate(toDate)
                        .build()
                ).single();
    }

    @Override
    public List<RevenueResponse> getDailyShopRevenueRanking(Long userId,LocalDate fromDate, LocalDate toDate) {
        String query = "SELECT\n" +
                "    s.id as shop_id,\n" +
                "    s.name as shop_name,\n" +
                "    COALESCE(SUM(\n" +
                "        CASE WHEN od.payment_method = 'CASH'\n" +
                "        THEN it.total_price ELSE 0 END\n" +
                "    ), 0) AS cash_revenue,\n" +
                "    COALESCE(SUM(\n" +
                "        CASE WHEN od.payment_method = 'BANKING'\n" +
                "        THEN it.total_price ELSE 0 END\n" +
                "    ), 0) AS banking_revenue\n" +
                "FROM tbl_shop s\n" +
                "LEFT JOIN tbl_area ar ON ar.shop_id = s.id\n" +
                "LEFT JOIN tbl_table tb ON tb.area_id = ar.id\n" +
                "LEFT JOIN tbl_order od\n" +
                "    ON od.table_id = tb.id\n" +
                "    AND od.paid_at >= :from\n" +
                "    AND od.paid_at < :to\n" +
                "    AND od.payment_method IN ('CASH', 'BANKING')\n" +
                "LEFT JOIN tbl_order_item it\n" +
                "    ON it.order_id = od.id\n" +
                "    AND it.status = 'ACTIVE'\n" +
                "WHERE s.user_id = :userId\n" +
                "GROUP BY s.id\n" +
                "ORDER BY s.id ASC;";
        return jdbc.sql(query)
                .param("from", fromDate.atStartOfDay())
                .param("to", toDate.atStartOfDay())
                .param("userId",userId)
                .query((rs, rowNum) -> RevenueResponse.builder()
                        .shopId(rs.getLong("shop_id"))
                        .shopName(rs.getString("shop_name"))
                        .cashRevenue(rs.getBigDecimal("cash_revenue"))
                        .bankingRevenue(rs.getBigDecimal("banking_revenue"))
                        .fromDate(fromDate)
                        .toDate(toDate)
                        .build()
                ).list();
    }

    @Override
    public DailyAttendanceStatisticsResponse getDailyAttendanceStatistics(Long shopId, LocalDate fromDate) {
        String query="SELECT \n" +
                "    COUNT(CASE\n" +
                "        WHEN\n" +
                "            at.type = 'CHECK_IN'\n" +
                "                AND TIME(at.created_at) > TIME(sh.start_time)\n" +
                "        THEN\n" +
                "            1\n" +
                "    END) AS late_count,\n" +
                "    COUNT(CASE\n" +
                "        WHEN\n" +
                "            at.type = 'CHECK_OUT'\n" +
                "                AND TIME(at.created_at) < TIME(sh.end_time)\n" +
                "        THEN\n" +
                "            1\n" +
                "    END) AS early_leave_count,\n" +
                "    (SELECT \n" +
                "            COUNT(*)\n" +
                "        FROM\n" +
                "            (SELECT \n" +
                "                ws.id\n" +
                "            FROM\n" +
                "                tbl_attendance att\n" +
                "            INNER JOIN tbl_work_schedule ws ON att.work_schedule_id = ws.id\n" +
                "            INNER JOIN tbl_shift sh ON ws.shift_id = sh.id\n" +
                "            WHERE\n" +
                "                ws.date = :date\n" +
                "            GROUP BY ws.id\n" +
                "            HAVING COUNT(att.id) = 2\n" +
                "                AND SUM(att.type = 'CHECK_IN') = 1\n" +
                "                AND SUM(att.type = 'CHECK_OUT') = 1\n" +
                "                AND SUM(CASE\n" +
                "                WHEN\n" +
                "                    att.type = 'CHECK_IN'\n" +
                "                        AND TIME(att.created_at) <= TIME(sh.start_time)\n" +
                "                THEN\n" +
                "                    1\n" +
                "                WHEN\n" +
                "                    att.type = 'CHECK_OUT'\n" +
                "                        AND TIME(att.created_at) >= TIME(sh.end_time)\n" +
                "                THEN\n" +
                "                    1\n" +
                "                ELSE 0\n" +
                "            END) = 2) AS valid_ws) AS valid_count\n" +
                "FROM\n" +
                "    tbl_work_schedule ws\n" +
                "        LEFT JOIN\n" +
                "    tbl_shift sh ON ws.shift_id = sh.id and sh.shop_id=:shopId\n" +
                "        LEFT JOIN\n" +
                "    tbl_attendance at ON at.work_schedule_id = ws.id\n" +
                "        AND at.type IN ('CHECK_IN' , 'CHECK_OUT')\n" +
                "WHERE\n" +
                "    ws.date = :date\n" +
                "    \n" +
                ";";
        return jdbc.sql(query)
                .param("shopId",shopId)
                .param("date",fromDate)
                .query((rs,rowNum)->DailyAttendanceStatisticsResponse.builder()
                        .lateCount(rs.getInt("late_count"))
                        .earlyLeaveCount(rs.getInt("early_leave_count"))
                        .validCount(rs.getInt("valid_count"))
                        .build())
                .single();
    }

    @Override
    public List<DailyIngredientConsumptionResponse> getDailyIngredientConsumption(Long shopId, LocalDate fromDate, LocalDate toDate) {
        String query = "SELECT\n" +
                "    i.id AS ingredient_id,\n" +
                "    i.name AS ingredient_name,\n" +
                "    sum(oi.quantity*ri.quantity) as total_consumption\n" +
                "FROM tbl_ingredient i\n" +
                "INNER JOIN tbl_recipe_ingredient ri\n" +
                "    ON ri.ingredient_id = i.id\n" +
                "INNER JOIN tbl_recipe r\n" +
                "    ON r.id = ri.recipe_id\n" +
                "INNER JOIN tbl_product p\n" +
                "    ON p.id = r.product_id\n" +
                "INNER JOIN tbl_order_item oi\n" +
                "    ON oi.product_id = p.id\n" +
                "INNER JOIN tbl_order o\n" +
                "    ON o.id = oi.order_id\n" +
                "WHERE o.paid_at >= :fromDate\n" +
                "  AND o.paid_at < :toDate\n" +
                "  AND i.shop_id=:shopId\n" +
                "  AND i.status='ACTIVE'\n" +
                "GROUP BY i.id, i.name\n" +
                "order by total_consumption desc\n" +
                ";";
        return jdbc.sql(query)
                .param("fromDate", fromDate.atStartOfDay())
                .param("toDate", toDate.atStartOfDay())
                .param("shopId",shopId)
                .query((rs, rowNum) -> DailyIngredientConsumptionResponse.builder()
                        .ingredientId(rs.getLong("ingredient_id"))
                        .ingredientName(rs.getString("ingredient_name"))
                        .totalConsumption(rs.getBigDecimal("total_consumption"))
                        .build()
                ).list();
    }

    @Override
    public List<DailySellingProductResponse> getDailySellingProductsRanking(Long shopId, LocalDate fromDate, LocalDate toDate) {
        String query = "SELECT \n" +
                "    p.id as product_id, p.name as product_name, SUM(it.quantity) AS sale_quantity\n" +
                "FROM\n" +
                "    tbl_product p\n" +
                "        INNER JOIN\n" +
                "    tbl_order_item it ON it.product_id = p.id\n" +
                "        INNER JOIN\n" +
                "    tbl_order o ON it.order_id = o.id\n" +
                "        INNER JOIN\n" +
                "    tbl_category c ON p.category_id = c.id\n" +
                "        INNER JOIN\n" +
                "    tbl_shop s ON c.shop_id = s.id\n" +
                "WHERE\n" +
                "    o.paid_at >= :fromDate\n" +
                "        AND o.paid_at < :toDate\n" +
                "        AND it.status = 'ACTIVE'\n" +
                "        AND s.id = :shopId\n" +
                "GROUP BY p.id , p.name\n" +
                "ORDER BY sale_quantity DESC;";
        return jdbc.sql(query)
                .param("fromDate", fromDate.atStartOfDay())
                .param("toDate", toDate.atStartOfDay())
                .param("shopId",shopId)
                .query((rs, rowNum) -> DailySellingProductResponse.builder()
                        .productId(rs.getLong("product_id"))
                        .productName(rs.getString("product_name"))
                        .saleQuantity(rs.getInt("sale_quantity"))
                        .build()
                ).list();
    }

    @Override
    public List<OrderItemCancellationResponse> getOrderItemCancellationReport(Long shopId, LocalDate fromDate, LocalDate toDate) {
        String query = "SELECT \n" +
                "    p.id as product_id, p.name as product_name, SUM(it.quantity) AS cancelled_quantity\n" +
                "FROM\n" +
                "    tbl_order_item it\n" +
                "        INNER JOIN\n" +
                "    tbl_product p ON it.product_id = p.id\n" +
                "        INNER JOIN\n" +
                "    tbl_category c ON p.category_id = c.id\n" +
                "        INNER JOIN\n" +
                "    tbl_shop s ON c.shop_id = s.id\n" +
                "WHERE\n" +
                "    it.deleted_at >= :fromDate\n" +
                "        AND it.deleted_at < :toDate\n" +
                "        AND s.id = :shopId\n" +
                "GROUP BY p.id , p.name\n" +
                "ORDER BY cancelled_quantity DESC;";
        return jdbc.sql(query)
                .param("fromDate", fromDate.atStartOfDay())
                .param("toDate", toDate.atStartOfDay())
                .param("shopId",shopId)
                .query((rs, rowNum) -> OrderItemCancellationResponse.builder()
                        .productId(rs.getLong("product_id"))
                        .productName(rs.getString("product_name"))
                        .cancelledQuantity(rs.getInt("cancelled_quantity"))
                        .build()
                ).list();
    }

    @Override
    public List<LowStockIngredientResponse> getLowStockIngredients(Long shopId) {
        String query = "SELECT \n" +
                "    i.id AS ingredient_id,\n" +
                "    i.name AS ingredient_name,\n" +
                "    i.current_stock AS current_stock,\n" +
                "    i.min_stock AS min_stock\n" +
                "FROM\n" +
                "    tbl_ingredient i\n" +
                "WHERE\n" +
                "    i.shop_id = :shopId\n" +
                "        AND i.current_stock < i.min_stock\n" +
                "ORDER BY i.min_stock - i.current_stock DESC;";
        return jdbc.sql(query)
                .param("shopId",shopId)
                .query((rs, rowNum) -> LowStockIngredientResponse.builder()
                        .ingredientId(rs.getLong("ingredient_id"))
                        .ingredientName(rs.getString("ingredient_name"))
                        .minStock(rs.getBigDecimal("current_stock"))
                        .currentStock(rs.getBigDecimal("min_stock"))
                        .build()
                ).list();
    }

    @Override
    public DailyOrdersStatisticsResponse getDailyOrdersStatistics(Long shopId, LocalDate fromDate, LocalDate toDate) {
        String query = "SELECT \n" +
                "    COUNT(CASE\n" +
                "        WHEN\n" +
                "            o.payment_status = 'PENDING'\n" +
                "                AND o.order_status NOT IN ('MERGED' , 'CANCELLED')\n" +
                "        THEN\n" +
                "            1\n" +
                "    END) AS pending,\n" +
                "    COUNT(CASE\n" +
                "        WHEN\n" +
                "            o.payment_status = 'COMPLETED'\n" +
                "                AND o.order_status = 'PAID'\n" +
                "        THEN\n" +
                "            1\n" +
                "    END) AS completed,\n" +
                "    COUNT(CASE\n" +
                "        WHEN o.order_status = 'CANCELLED' THEN 1\n" +
                "    END) AS cancelled\n" +
                "FROM\n" +
                "    tbl_order o\n" +
                "        INNER JOIN\n" +
                "    tbl_table tb ON o.table_id = tb.id\n" +
                "        INNER JOIN\n" +
                "    tbl_area a ON tb.area_id = a.id\n" +
                "        INNER JOIN\n" +
                "    tbl_shop s ON a.shop_id = s.id\n" +
                "WHERE\n" +
                "    s.id = :shopId\n" +
                "        AND o.created_at >= :from\n" +
                "        AND o.created_at < :to\n" +
                ";";
        return jdbc.sql(query)
                .param("from", fromDate.atStartOfDay())
                .param("to", toDate.atStartOfDay())
                .param("shopId", shopId)
                .query((rs, rowNum) -> DailyOrdersStatisticsResponse.builder()
                        .pending(rs.getInt("pending"))
                        .completed(rs.getInt("completed"))
                        .cancelled(rs.getInt("cancelled"))
                        .build()
                ).single();
    }

    @Override
    public List<IngredientTrainingDatasetDTO> getTrainingDataset(Long shopId, LocalDate fromDate, LocalDate toDate, Long ingredientId) {
        // 1. Set variables
        jdbc.sql("SET @date = :fromDate")
                .param("fromDate", fromDate)
                .update();

        jdbc.sql("SET @toDate = :toDate")
                .param("toDate", toDate)
                .update();

        jdbc.sql("SET @shop_id = :shopId")
                .param("shopId", shopId)
                .update();

        jdbc.sql("SET @ingredient_id = :ingredientId")
                .param("ingredientId", ingredientId)
                .update();

        // 2. Create temporary table
        jdbc.sql("DROP TEMPORARY TABLE IF EXISTS temp_dataset")
                .update();

        jdbc.sql("""
        CREATE TEMPORARY TABLE temp_dataset (
            date DATE,
            is_weekend TINYINT,
            consumption_lag_1 DECIMAL(15, 2),
            consumption_lag_7 DECIMAL(15, 2),
            consumption_lag_30 DECIMAL(15, 2),
            related_product_quantity_lag_1 INT,
            actual_consumption DECIMAL(15, 2)
        )
        """)
                .update();

        // 3. Call procedure
        jdbc.sql("""
                        CALL sp_get_ingredient_training_dataset(
                            @date, @toDate, @shop_id, @ingredient_id
                        )
                        """)
                .update();

        // 4. Get dataset
        return jdbc.sql("""
        SELECT * FROM temp_dataset ORDER BY date
        """)
                .query(IngredientTrainingDatasetDTO.class)
                .list();
    }

    @Override
    public IngredientPredictionDTO getPredictionData(Long shopId, LocalDate date, Long ingredientId) {
        return jdbc.sql(
                "SELECT\n" +
                        "    (case when WEEKDAY(:date) IN (5, 6) THEN 1\n" +
                        "        ELSE 0\n" +
                        "    END) AS is_weekend,\n" +
                        "    get_ingredient_consumption(\n" +
                        "        subdate(:date,interval 1 day),\n" +
                        "        :shop_id,\n" +
                        "        1\n" +
                        "    ) AS consumption_lag_1,\n" +
                        "    get_ingredient_consumption(\n" +
                        "        subdate(:date,interval 7 day),\n" +
                        "        :shop_id,\n" +
                        "        1\n" +
                        "    ) AS consumption_lag_7,\n" +
                        "    get_ingredient_consumption(\n" +
                        "        subdate(:date,interval 30 day),\n" +
                        "        :shop_id,\n" +
                        "        1\n" +
                        "    ) AS consumption_lag_30,\n" +
                        "    (\n" +
                        "    SELECT COALESCE(SUM(oi.quantity), 0)\n" +
                        "    FROM tbl_order_item oi\n" +
                        "    INNER JOIN tbl_order o ON oi.order_id = o.id\n" +
                        "    INNER JOIN tbl_product p ON oi.product_id = p.id\n" +
                        "    INNER JOIN tbl_category c ON p.category_id = c.id\n" +
                        "    INNER JOIN tbl_recipe r ON r.product_id = p.id\n" +
                        "    INNER JOIN tbl_recipe_ingredient ri ON ri.recipe_id = r.id\n" +
                        "    WHERE o.paid_at >= DATE_SUB(:date, INTERVAL 1 DAY)\n" +
                        "      AND o.paid_at < :date\n" +
                        "      AND c.shop_id = :shop_id\n" +
                        "      AND ri.ingredient_id = :ingredient_id\n" +
                        ") AS related_product_quantity_lag_1\n" +
                        "FROM tbl_ingredient i\n" +
                        "WHERE i.id = :ingredient_id;"
        )
                .param("shop_id",shopId)
                .param("ingredient_id",ingredientId)
                .param("date",date)
                .query(IngredientPredictionDTO.class)
                .single();
    }

    @Override
    public SystemStatisticsResponse getSystemStatistics() {
        return null;
    }


}

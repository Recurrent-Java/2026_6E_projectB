package com.recurrent.projectB.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 管理者側の注文管理
 */
@Service
@RequiredArgsConstructor
public class AdminOrderService {

    private final JdbcTemplate jdbcTemplate;

    /**
     * 管理者側の注文一覧を取得
     */
    @Transactional(readOnly = true)
    public List<OrderRow> getOrderList() {

        String sql = """
                SELECT
                    o.order_id,
                    o.ordered_at,
                    u.name AS member_name,
                    o.total_amount,
                    o.shipping_postal_code,
                    o.shipping_address,
                    o.shipping_status,
                    od.product_name,
                    od.quantity
                FROM orders o
                INNER JOIN users u
                    ON o.user_id = u.user_id
                LEFT JOIN order_details od
                    ON o.order_id = od.order_id
                ORDER BY
                    o.ordered_at DESC,
                    o.order_id DESC,
                    od.order_detail_id ASC
                """;

        // 注文番号ごとに商品をまとめる
        return jdbcTemplate.query(sql, rs -> {

            Map<Integer, OrderRow> orderMap =
                    new LinkedHashMap<>();

            while (rs.next()) {

                Integer orderId = rs.getInt("order_id");

                OrderRow order = orderMap.get(orderId);

                // 初めて取得する注文の場合
                if (order == null) {

                    order = new OrderRow(
                            orderId,
                            rs.getTimestamp("ordered_at")
                                    .toLocalDateTime(),
                            rs.getString("member_name"),
                            new ArrayList<>(),
                            rs.getInt("total_amount"),
                            rs.getString("shipping_postal_code"),
                            rs.getString("shipping_address"),
                            rs.getString("shipping_status"));

                    orderMap.put(orderId, order);
                }

                // 注文した商品名・数量を追加
                String productName = rs.getString("product_name");

                if (productName != null) {
                    order.getProducts().add(
                            productName + " ×"
                            + rs.getInt("quantity"));
                }
            }

            return new ArrayList<>(orderMap.values());
        });
    }

    /**
     * 注文一覧画面の表示用データ
     */
    @Getter
    @AllArgsConstructor
    public static class OrderRow {

        private Integer orderId;
        private LocalDateTime orderedAt;
        private String memberName;
        private List<String> products;
        private Integer totalAmount;
        private String shippingPostalCode;
        private String shippingAddress;
        private String shippingStatus;
    }
}
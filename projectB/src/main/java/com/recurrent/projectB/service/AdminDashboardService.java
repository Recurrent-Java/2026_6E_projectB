package com.recurrent.projectB.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

/**
 * 管理画面ダッシュボード（/admin）に出す件数と最近の注文
 */
@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final JdbcTemplate jdbcTemplate;

    /**
     * 件数カードに出す値
     *   todayOrders    … 本日の注文
     *   pendingOrders  … 未発送の注文（注文受付・発送準備中）
     *   onSaleProducts … 販売中の商品
     *   allProducts    … 商品の総数（削除済みは除く）
     *   members        … 会員数（退会済みは除く）
     *   openInquiries  … 未対応のお問い合わせ
     */
    public record Summary(int todayOrders, int pendingOrders, int onSaleProducts,
            int allProducts, int members, int openInquiries) {
    }

    /**
     * 最近の注文（1件分）
     *   status … 発送ステータス（注文受付・発送準備中・発送済み・キャンセル）
     */
    public record RecentOrder(int orderId, LocalDateTime orderedAt, String name,
            int totalAmount, String status) {

        /** 状況の色（admin/css/parts.css の .st-0〜.st-3） */
        public int statusNo() {
            return switch (status) {
                case "注文受付" -> 0;
                case "発送準備中" -> 1;
                case "発送済み" -> 2;
                default -> 3;
            };
        }
    }

    /** 件数カードの値をまとめて取得 */
    public Summary getSummary() {
        return new Summary(
                count("SELECT COUNT(*) FROM orders WHERE DATE(ordered_at) = CURDATE()"),
                count("SELECT COUNT(*) FROM orders WHERE shipping_status IN ('注文受付', '発送準備中')"),
                count("SELECT COUNT(*) FROM products WHERE sales_status = '販売中'"),
                count("SELECT COUNT(*) FROM products WHERE sales_status <> '削除済み'"),
                count("SELECT COUNT(*) FROM users WHERE status = '有効'"),
                count("SELECT COUNT(*) FROM inquiries WHERE status = '未対応'"));
    }

    /** 最近の注文（新しい順に limit 件） */
    public List<RecentOrder> findRecentOrders(int limit) {
        return jdbcTemplate.query("""
                SELECT order_id, ordered_at, shipping_name, total_amount, shipping_status
                FROM orders
                ORDER BY ordered_at DESC, order_id DESC
                LIMIT ?
                """,
                (rs, i) -> new RecentOrder(
                        rs.getInt("order_id"),
                        rs.getTimestamp("ordered_at").toLocalDateTime(),
                        rs.getString("shipping_name"),
                        rs.getInt("total_amount"),
                        rs.getString("shipping_status")),
                limit);
    }

    private int count(String sql) {
        Integer n = jdbcTemplate.queryForObject(sql, Integer.class);
        return n == null ? 0 : n;
    }
}
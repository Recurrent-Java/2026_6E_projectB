package com.recurrent.projectB.service;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * トップページ（人気投票ランキング・新着・おすすめの各3件）
 * 対象は「販売中」の商品だけ
 */
@Service
@RequiredArgsConstructor
public class TopService {

    private static final int LIMIT = 3;

    private final JdbcTemplate jdbcTemplate;

    /** トップに並べる商品カード */
    @Getter
    @AllArgsConstructor
    public static class TopCard {
        private Integer productId;
        private String name;
        private String imageUrl;
        private Integer price;
        private String prefectureName;
        /** 順位（ランキングのみ。同じ票数は同じ順位） */
        private Integer rank;
        /** 累計の投票数（ランキングのみ） */
        private Integer votes;
    }

    /** 人気投票ランキング上位3件（投票が1票以上の商品のみ） */
    public List<TopCard> findRanking() {
        String sql = """
                SELECT p.product_id, p.name, p.image_url, p.price, pf.name AS prefecture_name,
                       COUNT(v.vote_id) AS votes,
                       RANK() OVER (ORDER BY COUNT(v.vote_id) DESC) AS rnk
                FROM products p
                JOIN prefectures pf ON pf.prefecture_id = p.prefecture_id
                JOIN votes v ON v.product_id = p.product_id
                WHERE p.sales_status = '販売中'
                GROUP BY p.product_id, p.name, p.image_url, p.price, pf.name
                ORDER BY votes DESC, p.product_id
                LIMIT ?
                """;
        return jdbcTemplate.query(sql, (rs, i) -> new TopCard(
                rs.getInt("product_id"),
                rs.getString("name"),
                rs.getString("image_url"),
                rs.getInt("price"),
                rs.getString("prefecture_name"),
                rs.getInt("rnk"),
                rs.getInt("votes")), LIMIT);
    }

    /** 新着3件（登録日の新しい順。同じ日時なら商品IDの大きい順） */
    public List<TopCard> findNewArrivals() {
        String sql = """
                SELECT p.product_id, p.name, p.image_url, p.price, pf.name AS prefecture_name
                FROM products p
                JOIN prefectures pf ON pf.prefecture_id = p.prefecture_id
                WHERE p.sales_status = '販売中'
                ORDER BY p.created_at DESC, p.product_id DESC
                LIMIT ?
                """;
        return jdbcTemplate.query(sql, (rs, i) -> card(rs.getInt("product_id"), rs.getString("name"),
                rs.getString("image_url"), rs.getInt("price"), rs.getString("prefecture_name")), LIMIT);
    }

    /** おすすめ3件（おすすめフラグがTRUEの商品） */
    public List<TopCard> findRecommended() {
        String sql = """
                SELECT p.product_id, p.name, p.image_url, p.price, pf.name AS prefecture_name
                FROM products p
                JOIN prefectures pf ON pf.prefecture_id = p.prefecture_id
                WHERE p.sales_status = '販売中' AND p.is_recommended = TRUE
                ORDER BY p.product_id
                LIMIT ?
                """;
        return jdbcTemplate.query(sql, (rs, i) -> card(rs.getInt("product_id"), rs.getString("name"),
                rs.getString("image_url"), rs.getInt("price"), rs.getString("prefecture_name")), LIMIT);
    }

    private TopCard card(Integer productId, String name, String imageUrl, Integer price, String prefectureName) {
        return new TopCard(productId, name, imageUrl, price, prefectureName, null, null);
    }
}

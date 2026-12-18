package com.recurrent.projectB.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 地域から探す（日本地図・地方ごとの商品）
 * 商品数は「販売中」の商品だけを数える
 */
@Service
@RequiredArgsConstructor
public class AreaService {

    private final JdbcTemplate jdbcTemplate;

    /** 地方（一覧・地図のラベル用） */
    @Getter
    @AllArgsConstructor
    public static class RegionItem {
        private Integer regionId;
        private String name;
        private Integer productCount;
    }

    /** 地域ページに並べる商品 */
    @Getter
    @AllArgsConstructor
    public static class RegionProduct {
        private Integer productId;
        private String name;
        private String imageUrl;
        private Integer price;
        private String prefectureName;
        private String allergyStatus;
        /** 新着（販売中の商品の中で、登録日が新しい3件）なら true */
        private boolean newArrival;
    }

    /** 全地方と、地方ごとの販売中の商品数 */
    public List<RegionItem> findRegions() {
        String sql = """
                SELECT r.region_id, r.name, COUNT(p.product_id) AS product_count
                FROM regions r
                LEFT JOIN prefectures pf ON pf.region_id = r.region_id
                LEFT JOIN products p ON p.prefecture_id = pf.prefecture_id AND p.sales_status = '販売中'
                GROUP BY r.region_id, r.name
                ORDER BY r.region_id
                """;
        return jdbcTemplate.query(sql, (rs, i) -> new RegionItem(
                rs.getInt("region_id"),
                rs.getString("name"),
                rs.getInt("product_count")));
    }

    /** 地図に表示する商品数（キー：地方ID） */
    public Map<Integer, Integer> countByRegion() {
        Map<Integer, Integer> counts = new HashMap<>();
        for (RegionItem region : findRegions()) {
            counts.put(region.getRegionId(), region.getProductCount());
        }
        return counts;
    }

    /** 地方を1件取得（存在しない地方IDなら空） */
    public Optional<RegionItem> findRegion(Integer regionId) {
        return findRegions().stream()
                .filter(region -> region.getRegionId().equals(regionId))
                .findFirst();
    }

    /** 地方に属する販売中の商品（都道府県順 → 商品ID順） */
    public List<RegionProduct> findProducts(Integer regionId) {
        List<Integer> newIds = jdbcTemplate.queryForList("""
                SELECT product_id FROM products
                WHERE sales_status = '販売中'
                ORDER BY created_at DESC, product_id DESC
                LIMIT 3
                """, Integer.class);

        String sql = """
                SELECT p.product_id, p.name, p.image_url, p.price, p.allergy_status, pf.name AS prefecture_name
                FROM products p
                JOIN prefectures pf ON pf.prefecture_id = p.prefecture_id
                WHERE pf.region_id = ? AND p.sales_status = '販売中'
                ORDER BY pf.prefecture_id, p.product_id
                """;
        return jdbcTemplate.query(sql, (rs, i) -> new RegionProduct(
                rs.getInt("product_id"),
                rs.getString("name"),
                rs.getString("image_url"),
                rs.getInt("price"),
                rs.getString("prefecture_name"),
                rs.getString("allergy_status"),
                newIds.contains(rs.getInt("product_id"))), regionId);
    }
}

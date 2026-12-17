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
 * 地域から探す（日本地図・地方・都道府県）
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

    /** 都道府県（地域ページの一覧用） */
    @Getter
    @AllArgsConstructor
    public static class PrefectureItem {
        private Integer prefectureId;
        private String name;
        private Integer productCount;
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

    /** 地方に属する都道府県と、都道府県ごとの販売中の商品数 */
    public List<PrefectureItem> findPrefectures(Integer regionId) {
        String sql = """
                SELECT pf.prefecture_id, pf.name, COUNT(p.product_id) AS product_count
                FROM prefectures pf
                LEFT JOIN products p ON p.prefecture_id = pf.prefecture_id AND p.sales_status = '販売中'
                WHERE pf.region_id = ?
                GROUP BY pf.prefecture_id, pf.name
                ORDER BY pf.prefecture_id
                """;
        return jdbcTemplate.query(sql, (rs, i) -> new PrefectureItem(
                rs.getInt("prefecture_id"),
                rs.getString("name"),
                rs.getInt("product_count")), regionId);
    }
}

package com.recurrent.projectB.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.recurrent.projectB.entity.Vote;

public interface VoteRepository
        extends JpaRepository<Vote, Integer> {

    /**
     * 商品ごとの投票数を取得
     */
    long countByProductId(Integer productId);

    /**
     * 累計投票ランキングを取得
     *
     * ・退会した会員の投票も集計する
     * ・販売中の商品のみ対象とする
     * ・投票数が0件の商品も表示する
     * ・同じ投票数の場合は同順位とする
     * ・同順位の場合は商品IDの昇順で表示する
     */
    @Query(value = """
        SELECT
            p.product_id AS productId,
            p.name AS productName,
            p.image_url AS imageUrl,
            p.price AS price,
            p.allergy_status AS allergyStatus,
            pf.name AS prefectureName,
            COUNT(v.vote_id) AS voteCount,
            RANK() OVER (
                ORDER BY COUNT(v.vote_id) DESC
            ) AS rankNo
        FROM products p
        INNER JOIN prefectures pf
            ON p.prefecture_id = pf.prefecture_id
        LEFT JOIN votes v
            ON p.product_id = v.product_id
        WHERE p.sales_status = '販売中'
        GROUP BY
            p.product_id,
            p.name,
            p.image_url,
            p.price,
            p.allergy_status,
            pf.name
        ORDER BY
            voteCount DESC,
            p.product_id ASC
        """, nativeQuery = true)
    List<VoteRanking> findVoteRanking();

    /**
     * ランキング取得結果
     */
    interface VoteRanking {

        // 商品ID
        Integer getProductId();

        // 商品名
        String getProductName();

        // 商品画像
        String getImageUrl();

        // 商品価格
        Integer getPrice();

        // アレルギー確認状況
        String getAllergyStatus();

        // 都道府県名
        String getPrefectureName();

        // 累計投票数
        Long getVoteCount();

        // ランキング順位
        Long getRankNo();
    }
}
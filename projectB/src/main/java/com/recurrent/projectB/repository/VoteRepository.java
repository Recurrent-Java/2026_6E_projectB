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
     * ・同じ投票数の場合は同順位とする
     */
    @Query(value = """
        SELECT
            p.product_id AS productId,
            p.product_name AS productName,
            COUNT(v.vote_id) AS voteCount,
            RANK() OVER (
                ORDER BY COUNT(v.vote_id) DESC
            ) AS rankNo
        FROM products p
        INNER JOIN votes v
            ON p.product_id = v.product_id
        WHERE p.sales_status = '販売中'
        GROUP BY
            p.product_id,
            p.product_name
        ORDER BY
            voteCount DESC,
            p.product_id ASC
        """, nativeQuery = true)
    List<VoteRanking> findVoteRanking();

    /**
     * ランキング取得結果
     */
    interface VoteRanking {

        Integer getProductId();

        String getProductName();

        Long getVoteCount();

        Long getRankNo();
    }
}
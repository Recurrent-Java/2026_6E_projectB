package com.recurrent.projectB.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.entity.Vote;
import com.recurrent.projectB.repository.VoteRepository;

import lombok.RequiredArgsConstructor;

/**
 * 商品投票処理
 */
@Service
@RequiredArgsConstructor
public class VoteService {

    private final VoteRepository voteRepository;
    private final JdbcTemplate jdbcTemplate;

    /**
     * 商品に投票する
     *
     * ・販売中の商品のみ投票可能
     * ・有効な会員のみ投票可能
     * ・投票券を1枚消費する
     * ・投票履歴を登録する
     * ・投票券の過剰消費を防止する
     */
    @Transactional
    public String vote(Integer userId, Integer productId) {

        // 販売中の商品を確認
        String productName = jdbcTemplate.query(
                """
                SELECT name
                FROM products
                WHERE product_id = ?
                  AND sales_status = '販売中'
                FOR SHARE
                """,
                rs -> rs.next() ? rs.getString("name") : null,
                productId);

        // 商品が存在しない場合・販売停止中の場合
        if (productName == null) {
            throw new IllegalArgumentException(
                    "この商品には投票できません。");
        }

        // 投票券を1枚消費する
        // 有効な会員かつ投票券が1枚以上ある場合のみ更新
        int updated = jdbcTemplate.update(
                """
                UPDATE users
                SET voting_tickets = voting_tickets - 1
                WHERE user_id = ?
                  AND status = ?
                  AND voting_tickets > 0
                """,
                userId,
                User.STATUS_ACTIVE);

        // 投票券不足・退会済みの場合
        if (updated == 0) {
            throw new IllegalStateException(
                    "投票券が不足しているか、投票できない会員です。");
        }

        // 投票履歴を登録
        Vote vote = new Vote();
        vote.setUserId(userId);
        vote.setProductId(productId);

        voteRepository.save(vote);

        // 投票した商品名を返す
        return productName;
    }
}
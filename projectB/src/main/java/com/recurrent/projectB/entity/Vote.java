package com.recurrent.projectB.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

/**
 * 投票履歴エンティティ
 * 退会後も投票履歴を保持し、
 * ランキングの集計対象とする。
 */
@Entity
@Table(name = "votes")
@Getter
public class Vote {

    // 投票ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vote_id")
    private Integer voteId;

    // 会員ID
    @Setter
    @Column(name = "user_id", nullable = false)
    private Integer userId;

    // 商品ID
    @Setter
    @Column(name = "product_id", nullable = false)
    private Integer productId;

    // 投票日時（DB側で自動登録）
    @Column(name = "voted_at", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime votedAt;
}
package com.recurrent.projectB.admin.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

/**
 * 管理者側の会員一覧表示用DTO
 */
@Getter
@Setter
public class AdminUserListDto {

    // 会員ID
    private Integer userId;

    // 氏名
    private String name;

    // メールアドレス
    private String email;

    // 電話番号
    private String phoneNumber;

    // 住所
    private String address;

    // 投票券の保有枚数
    private Integer votingTickets;

    // 注文数（キャンセル済みを含む）
    private long orderCount;

    // 会員登録日
    private LocalDateTime createdAt;

    // 会員ステータス
    private String status;

    // 未発送注文数
    private long unshippedOrderCount;
}
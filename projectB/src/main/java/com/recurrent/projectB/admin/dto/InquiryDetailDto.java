package com.recurrent.projectB.admin.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InquiryDetailDto {

    // お問い合わせID
    private Integer inquiryId;

    // 表示用お問い合わせ番号
    private String inquiryNumber;

    // 会員ID
    private Integer userId;

    // 現在の投票券枚数
    private Integer votingTickets;

    // お問い合わせ受付日時
    private LocalDateTime inquiredAt;

    // 受付時氏名
    private String name;

    // 受付時メールアドレス
    private String email;

    // 受付時電話番号
    private String tel;

    // お問い合わせ種別
    private String type;

    // 対象注文ID
    private Integer orderId;

    // お問い合わせ内容
    private String content;

    // 対応ステータス
    private String status;

    // 最終更新日時
    private LocalDateTime updatedAt;

    // 最終対応管理者ID
    private Integer adminId;

    // 対応メモ・対応履歴一覧
    private List<InquiryMemoDto> memos;
}
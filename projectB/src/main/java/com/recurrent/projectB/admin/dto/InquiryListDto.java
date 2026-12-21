package com.recurrent.projectB.admin.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InquiryListDto {

    // お問い合わせID
    private Integer inquiryId;

    // 表示用お問い合わせ番号（Q00000001など）
    private String inquiryNumber;

    // お問い合わせ受付日時
    private LocalDateTime inquiredAt;

    // 会員氏名
    private String name;

    // メールアドレス
    private String email;

    // お問い合わせ種別
    private String type;

    // お問い合わせ内容
    private String content;

    // 注文番号（任意）
    private Integer orderId;

    // 対応ステータス
    private String status;

    // 最終更新日時
    private LocalDateTime updatedAt;
}
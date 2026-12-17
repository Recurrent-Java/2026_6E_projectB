package com.recurrent.projectB.admin.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InquiryMemoDto {

    // 対応メモID
    private Integer memoId;

    // 対応管理者ID
    private Integer adminId;

    // 登録時の管理者ユーザー名
    private String adminUsername;

    // 対応メモ内容
    private String content;

    // 登録日時
    private LocalDateTime createdAt;

    // 自動記録フラグ
    // true：ステータス変更による自動記録
    // false：管理者による手動メモ
    private Boolean isSystem;
}
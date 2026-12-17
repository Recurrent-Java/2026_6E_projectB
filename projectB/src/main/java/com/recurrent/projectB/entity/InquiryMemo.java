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

@Entity
@Table(name = "inquiry_memos")
@Getter
@Setter
public class InquiryMemo {

    // メモID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "memo_id")
    private Integer memoId;

    // お問い合わせID
    @Column(name = "inquiry_id", nullable = false)
    private Integer inquiryId;

    // 管理者ID
    @Column(name = "admin_id")
    private Integer adminId;

    // 管理者ユーザー名
    @Column(name = "admin_username", nullable = false, length = 20)
    private String adminUsername;

    // メモ内容
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    // 登録日時
    @Column(name = "created_at", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // 自動記録フラグ
    @Column(name = "is_system", nullable = false)
    private Boolean isSystem = false;
}
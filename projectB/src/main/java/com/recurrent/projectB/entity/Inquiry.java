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
@Table(name = "inquiries")
@Getter
@Setter
public class Inquiry {
    // ステータス
    public static final String STATUS_UNHANDLED = "未対応";
    public static final String STATUS_IN_PROGRESS = "対応中";
    public static final String STATUS_COMPLETED = "対応済み";
    
    // お問い合わせID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inquiry_id")
    private Integer inquiryId;

    // 会員ID
    @Column(name = "user_id", nullable = false)
    private Integer userId;

    // お問い合わせ日時
    @Column(name = "inquired_at", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime inquiredAt;

    // お問い合わせ内容
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    // 対応ステータス
    @Column(name = "status", nullable = false, length = 20)
    private String status = STATUS_UNHANDLED;
    
    // 最終更新日時
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    // 対応管理者ID
    @Column(name = "admin_id")
    private Integer adminId;
    
    // 受付時氏名
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    // 受付時メールアドレス
    @Column(name = "email", nullable = false, length = 255)
    private String email;
    
    // 受付時電話番号(任意)
    @Column(name = "tel", length = 20)
    private String tel;
    
    // お問い合わせ種別
    @Column(name = "type", nullable = false, length = 30)
    private String type;
    
    // 対象注文ID(任意指定)
    @Column(name = "order_id")
    private Integer orderId;
}

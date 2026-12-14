package com.recurrent.projectB.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Orders {
    // 注文ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Integer orderId;

    // 会員
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    // 注文日
    @Column(name = "ordered_at", nullable = false)
    private LocalDateTime orderedAt;

    // 発送日
    @Column(name = "shipped_at")
    private LocalDateTime shippedAt;

    // 発送ステータス
    @Column(name = "shipping_status", nullable = false, length = 20)
    private String shippingStatus;

    // 合計金額
    @Column(name = "total_amount", nullable = false)
    private Integer totalAmount;

    // 配送先氏名
    @Column(name = "shipping_name", nullable = false, length = 100)
    private String shippingName;

    // 配送先郵便番号
    @Column(name = "shipping_postal_code", nullable = false, length = 10)
    private String shippingPostalCode;

    // 配送先住所
    @Column(name = "shipping_address", nullable = false, length = 255)
    private String shippingAddress;

    // 配送先電話番号
    @Column(name = "shipping_phone_number", nullable = false, length = 20)
    private String shippingPhoneNumber;

    // キャンセル日時
    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    // 支払い方法
    @Column(name = "payment_method", nullable = false, length = 20)
    private String paymentMethod;

    // 新規登録時の初期値設定
    @PrePersist
    public void prePersist() {

        if (orderedAt == null) {
            orderedAt = LocalDateTime.now();
        }

        if (shippingStatus == null) {
            shippingStatus = "注文受付";
        }
    }
}

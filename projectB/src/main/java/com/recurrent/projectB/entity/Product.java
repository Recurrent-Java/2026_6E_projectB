package com.recurrent.projectB.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "products")
@Getter
@Setter
public class Product {

    // 商品ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Integer productId;

    // カテゴリID
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // 都道府県ID
    @ManyToOne
    @JoinColumn(name = "prefecture_id", nullable = false)
    private Prefecture prefecture;

    // 商品名
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    // 商品画像
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    // 商品価格
    @Column(name = "price", nullable = false)
    private Integer price;

    // 商品説明
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // 原材料情報
    @Column(name = "ingredients", nullable = false, columnDefinition = "TEXT")
    private String ingredients;

    // 販売ステータス（初期値：販売中）
    @Column(name = "sales_status", nullable = false, length = 20)
    private String salesStatus = "販売中";

    // 登録日
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // 更新日
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // アレルギー確認状況（初期値：未確認）
    @Column(name = "allergy_status", nullable = false, length = 20)
    private String allergyStatus = "未確認";

    // おすすめフラグ（初期値：false）
    @Column(name = "is_recommended", nullable = false)
    private boolean isRecommended = false;

    // 内容量
    @Column(name = "content", length = 50)
    private String content;

    // 保存方法
    @Column(name = "storage", length = 255)
    private String storage;

    // 賞味期限
    @Column(name = "shelf_life", length = 50)
    private String shelfLife;

    // お届け目安
    @Column(name = "delivery_estimate", nullable = false, length = 50)
    private String deliveryEstimate;

    // 発送方法
    @Column(name = "shipping_method", nullable = false, length = 50)
    private String shippingMethod;

    // スイーツソムリエのひとこと
    @Column(name = "sommelier_comment", columnDefinition = "TEXT")
    private String sommelierComment;

    // 製造設備に関する注意事項
    @Column(name = "facility_notice", columnDefinition = "TEXT")
    private String facilityNotice;


    // 新規登録時の処理
    @PrePersist
    public void onCreate() {

        // 現在日時を取得
        LocalDateTime now = LocalDateTime.now();

        // 登録日時を設定
        if (createdAt == null) {
            createdAt = now;
        }

        // 更新日時を設定
        updatedAt = now;

        // 販売ステータスの初期値を設定
        if (salesStatus == null) {
            salesStatus = "販売中";
        }

        // アレルギー確認状況の初期値を設定
        if (allergyStatus == null) {
            allergyStatus = "未確認";
        }

        // 原材料情報の確認
        validateIngredients();
    }


    // 更新時の処理
    @PreUpdate
    public void onUpdate() {

        // 更新日時を現在日時に変更
        updatedAt = LocalDateTime.now();

        // 原材料情報の確認
        validateIngredients();
    }


    // 原材料情報の空白チェック
    private void validateIngredients() {

        if (ingredients == null || ingredients.isBlank()) {
            throw new IllegalArgumentException(
                "原材料情報を入力してください。"
            );
        }
    }
}
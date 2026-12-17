package com.recurrent.projectB.entity;

import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "product_allergens")
@IdClass(ProductAllergen.ProductAllergenId.class)
@Getter
@Setter
public class ProductAllergen {

    // 商品ID（主キー・外部キー）
    @Id
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // アレルギーID（主キー・外部キー）
    @Id
    @ManyToOne
    @JoinColumn(name = "allergen_id", nullable = false)
    private Allergen allergen;


    // 複合主キーを管理する内部クラス
    @Getter
    @Setter
    @EqualsAndHashCode
    @NoArgsConstructor
    public static class ProductAllergenId implements Serializable {

        private static final long serialVersionUID = 1L;

        // 商品ID
        private Integer product;

        // アレルギーID
        private Integer allergen;

    }
}
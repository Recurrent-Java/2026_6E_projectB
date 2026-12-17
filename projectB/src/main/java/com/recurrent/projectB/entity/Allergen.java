package com.recurrent.projectB.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "allergens")
@Getter
@Setter
public class Allergen {

    // アレルギーID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "allergen_id")
    private Integer allergenId;

    // アレルギー品目名
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    // 英語コード
    @Column(name = "code", nullable = false, length = 50, unique = true)
    private String code;

    // 特定原材料区分
    // 1：特定原材料
    // 2：特定原材料に準ずるもの
    @Column(name = "allergen_type", nullable = false)
    private Integer allergenType;

}
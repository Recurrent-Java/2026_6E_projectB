package com.recurrent.projectB.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "products")
@Getter
@Setter
public class Products {
	
	// 商品ID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "product_id")
	private Integer productId;
	
	// カテゴリ
	@ManyToOne
	@JoinColumn(name = "category_id", nullable = false)
	private Categories category;
	
	// 都道府県
	@ManyToOne
	@JoinColumn(name = "prefecture_id", nullable = false)
	private Prefectures prefecture;
	
	// 商品名
	@Column(name = "name", nullable = false, length = 200)
	private String name;
	
	// 商品価格
	@Column(name = "price", nullable = false)
	private Integer price;
	
	// 商品説明
	@Column(name = "description", columnDefinition = "TEXT")
	private String description;
	
	// 原材料情報
	@Column(name = "ingredients", nullable = false, columnDefinition = "TEXT")
	private String ingredients;
	
	// 販売ステータス
	@Column(name = "sales_status", nullable = false, length = 20)
	private String saleStatus = "販売中";
	
	// 登録日時
	@Column(name = "created_at", nullable = false, insertable = false, updatable = false)
	private LocalDateTime createdAt;
	
	// 更新日時
	@Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
	private LocalDateTime updatesAt;
	
	// アレルギー確認状況
	@Column(name = "allergy_status", nullable = false, length =20)
	private String allergystatus = "未確認";
	
	// おすすめフラグ
	@Column(name = "is_recommended", nullable = false)
	private boolean isReccomended = false;
	
	// 内容量
	@Column(name = "content", length = 50)
	private String content;
	
	// 保存方法
	@Column(name = "storage", length = 20)
	private String storage;
	
	// 賞味期限
	@Column(name = "shelf_life", length = 50)
	private String shelfLife;
	
	// アレルギー品目
	@ManyToMany
	@JoinTable(
			name = "product_allergens", 
			joinColumns = @JoinColumn(name = "product_id"),
			inverseJoinColumns = @JoinColumn(name = "allergen_id")
	)
	private List<Allergens> allergens = new ArrayList<>();
	

}

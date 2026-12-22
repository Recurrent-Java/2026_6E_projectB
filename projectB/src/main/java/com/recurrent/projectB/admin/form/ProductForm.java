package com.recurrent.projectB.admin.form;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductForm {

	// 商品ID（編集時に使用）
	private Integer productId;

	// カテゴリID
	@NotNull(message = "カテゴリを選択してください。")
	@Positive
	private Integer categoryId;

	// 都道府県ID
	@NotNull(message = "都道府県を選択してください。")
	@Positive
	private Integer prefectureId;

	// 商品名
	@NotBlank(message = "商品名を入力してください。")
	@Size(max = 200, message = "商品名は200文字以内で入力してください。")
	private String name;

	// 商品画像の保存先パス
	@Size(max = 500, message = "画像パスは500文字以内で入力してください。")
	private String imageUrl;

	// アップロードする商品画像
	private MultipartFile imageFile;

	// 商品価格
	@NotNull(message = "価格を入力してください。")
	@Positive(message = "価格は1円以上で入力してください。")
	private Integer price;

	// 商品説明
	private String description;

	// 原材料情報
	@NotBlank(message = "原材料情報を入力してください。")
	private String ingredients;

	// 販売ステータス
	@NotBlank(message = "販売状況を選択してください。")
	@Pattern(regexp = "販売中|販売停止", message = "販売状況が正しくありません。")
	private String salesStatus = "販売中";

	// アレルギー確認状況
	@NotBlank(message = "アレルギー確認状況を選択してください。")
	@Pattern(regexp = "確認済み|未確認", message = "アレルギー確認状況が正しくありません。")
	private String allergyStatus = "未確認";

	// 商品に含まれるアレルギー品目ID一覧
	private List<Integer> allergenIds = new ArrayList<>();

	// おすすめ商品フラグ
	private boolean recommended = false;

	// 内容量
	@Size(max = 50, message = "内容量は50文字以内で入力してください。")
	private String content;

	// 保存方法
	@Size(max = 255, message = "保存方法は255文字以内で入力してください。")
	private String storage;

	// 賞味期限
	@Size(max = 50, message = "賞味期限は50文字以内で入力してください。")
	private String shelfLife;

	// お届け目安
	@Size(max = 50, message = "お届け目安は50文字以内で入力してください。")
	private String deliveryEstimate;

	// 発送方法（初期値：常温）
	@NotBlank(message = "発送方法を選択してください。")
	@Pattern(regexp = "常温|冷蔵|冷凍", message = "発送方法が正しくありません。")
	@Size(max = 50, message = "発送方法は50文字以内で入力してください。")
	private String shippingMethod = "常温";

	// スイーツソムリエのひとこと
	private String sommelierComment;

	// 製造設備に関する注意事項
	private String facilityNotice;

	// 販売中かどうかを取得
	public boolean isSelling() {

		return "販売中".equals(salesStatus);
	}

	// チェックボックスの値を販売ステータスに変換
	public void setSelling(boolean selling) {

		this.salesStatus = selling
				? "販売中"
				: "販売停止";
	}

}
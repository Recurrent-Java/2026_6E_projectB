package com.recurrent.projectB.shop.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InquiryForm {

    // 受付時電話番号（任意）
    @Size(max = 20, message = "電話番号は20文字以内で入力してください")
    @Pattern(
        regexp = "^([0-9]+(-[0-9]+)*)?$",
        message = "電話番号は半角数字とハイフンで正しく入力してください"
    )
    private String tel;

    // お問い合わせ種別
    @NotBlank(message = "お問い合わせ種別を選択してください")
    @Pattern(
        regexp = "商品について|ご注文・配送について|会員登録・ログインについて|投票・ランキングについて|その他",
        message = "正しいお問い合わせ種別を選択してください"
    )
    private String type;

    // 対象注文ID（任意）
    private Integer orderId;

    // お問い合わせ内容
    @NotBlank(message = "お問い合わせ内容を入力してください")
    @Size(min = 10, max = 1000,
          message = "お問い合わせ内容は10文字以上1000文字以内で入力してください")
    private String content;
    
    // お問い合わせ種別が空欄の場合はnullに変換
    public void setType(String type) {
        this.type = (type == null || type.isBlank()) ? null : type;
    }

    // お問い合わせ内容が空欄の場合はnullに変換
    public void setContent(String content) {
        this.content = (content == null || content.isBlank()) ? null : content;
    }
}
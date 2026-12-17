package com.recurrent.projectB.shop.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderForm {

    // 配送先氏名
    @NotBlank(message = "お名前を入力してください")
    @Size(max = 100, message = "お名前は100文字以内で入力してください")
    private String shippingName;

    // 配送先電話番号
    @NotBlank(message = "電話番号を入力してください")
    @Size(max = 20, message = "電話番号は20文字以内で入力してください")
    @Pattern(regexp = "^[0-9]+(-[0-9]+)*$", message = "電話番号は半角数字とハイフンで入力してください")
    private String shippingPhoneNumber;

    // 配送先郵便番号
    @NotBlank(message = "郵便番号を入力してください")
    @Pattern(regexp = "^[0-9]{3}-?[0-9]{4}$", message = "郵便番号を正しく入力してください")
    private String shippingPostalCode;

    // 配送先住所
    @NotBlank(message = "住所を入力してください")
    @Size(max = 255, message = "住所は255文字以内で入力してください")
    private String shippingAddress;

    // 支払い方法
    @NotBlank(message = "お支払い方法を選択してください")
    @Pattern(regexp = "クレジットカード|代金引換|コンビニ後払い", message = "正しいお支払い方法を選択してください")
    private String paymentMethod = "クレジットカード";
}


package com.recurrent.projectB.shop.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserEditForm {

    // 氏名
    @NotBlank(message = "氏名を入力してください")
    @Size(max = 100, message = "氏名は100文字以内で入力してください")
    private String name;

    // メールアドレス
    @NotBlank(message = "メールアドレスを入力してください")
    @Email(message = "正しいメールアドレスを入力してください")
    @Size(max = 255, message = "メールアドレスは255文字以内で入力してください")
    private String email;

    // 電話番号
    @NotBlank(message = "電話番号を入力してください")
    @Size(max = 20, message = "電話番号は20文字以内で入力してください")
    @Pattern(regexp = "^[0-9]+(-[0-9]+)*$", message = "電話番号は半角数字とハイフンで入力してください")
    private String phoneNumber;

    // 郵便番号
    @NotBlank(message = "郵便番号を入力してください")
    @Pattern(regexp = "^[0-9]{3}-?[0-9]{4}$", message = "郵便番号は7桁の半角数字で入力してください")
    private String postalCode;

    // 住所
    @NotBlank(message = "住所を入力してください")
    @Size(max = 255, message = "住所は255文字以内で入力してください")
    private String address;
}

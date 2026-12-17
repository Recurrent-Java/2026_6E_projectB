
package com.recurrent.projectB.shop.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegisterForm {

    // 氏名
    @NotBlank(message = "氏名を入力してください")
    @Size(max = 100, message = "氏名は100文字以内で入力してください")
    private String name;

    // メールアドレス
    @NotBlank(message = "メールアドレスを入力してください")
    @Email(message = "正しいメールアドレスを入力してください")
    @Size(max = 255, message = "メールアドレスは255文字以内で入力してください")
    private String email;

    // 電話番号（任意）
    @Size(max = 20, message = "電話番号は20文字以内で入力してください")
    @Pattern(regexp = "^([0-9]+(-[0-9]+)*)?$", message = "電話番号は半角数字とハイフンで入力してください")
    private String phoneNumber;

    // 郵便番号
    @NotBlank(message = "郵便番号を入力してください")
    @Pattern(regexp = "^[0-9]{3}-?[0-9]{4}$", message = "郵便番号は7桁の半角数字で入力してください")
    private String postalCode;

    // 住所
    @NotBlank(message = "住所を入力してください")
    @Size(max = 255, message = "住所は255文字以内で入力してください")
    private String address;

    // パスワード
    @NotBlank(message = "パスワードを入力してください")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).{8,}$", message = "パスワードは8文字以上で、英大文字・英小文字・数字を含めてください")
    private String password;

    // パスワード確認
    @NotBlank(message = "確認用パスワードを入力してください")
    private String passwordConfirm;

    // 利用規約への同意
    @AssertTrue(message = "利用規約への同意が必要です")
    private boolean agreedToTerms;

    // パスワードと確認用パスワードの一致確認
    @AssertTrue(message = "パスワードが一致しません")
    public boolean isPasswordMatching() {
        if (password == null || passwordConfirm == null) {
            return true;
        }
        return password.equals(passwordConfirm);
    }
}

package com.recurrent.projectB.admin.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminRegisterForm {

    // ユーザー名
    @NotBlank(message = "ユーザー名を入力してください。")
    @Size(max = 20, message = "ユーザー名は20文字以内で入力してください。")
    private String username;

    // 新規管理者のパスワード
    @NotBlank(message = "パスワードを入力してください。")
    @Pattern(
        regexp = "^(?=.*[a-zA-Z])(?=.*[0-9]).{8,}$",
        message = "パスワードは英字と数字を含む8文字以上で入力してください。"
    )
    private String password;

    // パスワード確認
    @NotBlank(message = "確認用パスワードを入力してください。")
    private String confirmPassword;

    // ログイン中の管理者のパスワード
    @NotBlank(message = "現在の管理者パスワードを入力してください。")
    private String currentPassword;
}
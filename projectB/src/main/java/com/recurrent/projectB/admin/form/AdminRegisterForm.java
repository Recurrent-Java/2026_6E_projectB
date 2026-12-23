package com.recurrent.projectB.admin.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminRegisterForm {

    // ユーザー名
    @NotBlank(message = "ユーザー名を入力してください。")
    @Pattern(
        regexp = "^[a-zA-Z0-9_]{3,20}$",
        message = "ユーザー名は半角英数字・アンダーバー3〜20文字で入力してください。"
    )
    private String username;

    // 新規管理者のパスワード
    @NotBlank(message = "パスワードを入力してください。")
    @Pattern(
        regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9]).{8,}$",
        message = "パスワードは8文字以上で、英大文字・英小文字・数字を含めてください。"
    )
    private String password;

    // パスワード確認
    @NotBlank(message = "確認用パスワードを入力してください。")
    private String confirmPassword;

    // ログイン中の管理者のパスワード
    @NotBlank(message = "現在の管理者パスワードを入力してください。")
    private String currentPassword;
}
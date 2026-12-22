package com.recurrent.projectB.admin.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminEditForm {

    // 編集対象の管理者ID
    @NotNull(message = "管理者IDが指定されていません。")
    private Integer adminId;

    // ユーザー名
    @NotBlank(message = "ユーザー名を入力してください。")
    @Size(max = 20, message = "ユーザー名は20文字以内で入力してください。")
    private String username;
    
    // 新しいパスワード（変更する場合のみ入力）
    private String password;

    // ログイン中の管理者のパスワード
    @NotBlank(message = "現在の管理者パスワードを入力してください。")
    private String currentPassword;
}
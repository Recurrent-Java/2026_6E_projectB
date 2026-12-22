package com.recurrent.projectB.admin.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminDeleteForm {

    // 削除対象の管理者ID
    @NotNull(message = "管理者IDが指定されていません。")
    private Integer adminId;

    // ログイン中の管理者のパスワード
    @NotBlank(message = "現在の管理者パスワードを入力してください。")
    private String currentPassword;
}
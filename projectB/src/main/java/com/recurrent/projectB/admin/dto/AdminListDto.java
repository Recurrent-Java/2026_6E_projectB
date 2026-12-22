package com.recurrent.projectB.admin.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminListDto {

    // 管理者ID
    private Integer adminId;

    // ユーザー名
    private String username;

    // ログイン中の管理者かどうか
    private boolean currentAdmin;
}
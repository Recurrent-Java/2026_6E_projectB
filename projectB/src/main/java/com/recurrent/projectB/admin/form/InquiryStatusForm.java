package com.recurrent.projectB.admin.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InquiryStatusForm {

    // 対応ステータス
    @NotBlank(message = "対応ステータスを選択してください")
    @Pattern(
        regexp = "未対応|対応中|対応済み",
        message = "正しい対応ステータスを選択してください"
    )
    private String status;
}
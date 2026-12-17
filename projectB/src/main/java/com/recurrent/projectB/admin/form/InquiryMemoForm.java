package com.recurrent.projectB.admin.form;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InquiryMemoForm {

    // 対応メモ内容
    @NotBlank(message = "対応メモを入力してください")
    private String content;
}
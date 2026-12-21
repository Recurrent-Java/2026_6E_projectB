package com.recurrent.projectB.admin.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectB.admin.dto.InquiryDetailDto;
import com.recurrent.projectB.admin.form.InquiryMemoForm;
import com.recurrent.projectB.admin.form.InquiryStatusForm;
import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.entity.Inquiry;
import com.recurrent.projectB.service.InquiryService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin/inquiries")
@RequiredArgsConstructor
public class AdminInquiryController {

    private final InquiryService inquiryService;

    // ========================================
    // お問い合わせ一覧・検索
    // ========================================
    @GetMapping
    public String list(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "type", required = false) String type,
            Model model) {

        // 管理者権限の確認
        getAdminId(loginUser);

        // 検索・絞り込み結果を取得
        var inquiries = inquiryService.searchInquiries(
                keyword, status, type);

        model.addAttribute("inquiries", inquiries);

        // 検索結果件数
        model.addAttribute("resultCount", inquiries.size());

        // お問い合わせ全件数
        model.addAttribute("totalCount",
                inquiryService.getTotalCount());

        // ステータス別件数
        long unhandledCount = inquiryService.getStatusCount(Inquiry.STATUS_UNHANDLED);

        model.addAttribute("unhandledCount", unhandledCount);

        // 共通サイドバー用の未対応件数
        model.addAttribute("inquiryCount", unhandledCount);

        model.addAttribute("inProgressCount",
                inquiryService.getStatusCount(Inquiry.STATUS_IN_PROGRESS));

        model.addAttribute("completedCount",
                inquiryService.getStatusCount(Inquiry.STATUS_COMPLETED));

        // お問い合わせ種別の選択肢
        model.addAttribute("inquiryTypes", List.of(
                "商品について",
                "ご注文・配送について",
                "会員登録・ログインについて",
                "投票・ランキングについて",
                "その他"));

        // 検索条件を画面に保持
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("type", type);

        return "admin/inquiry/list";
    }

    // ========================================
    // お問い合わせ詳細表示
    // ========================================
    @GetMapping("/{id}")
    public String detail(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            @PathVariable("id") Integer inquiryId,
            Model model) {

        // 管理者権限の確認
        getAdminId(loginUser);

        // 詳細情報取得
        setDetailModel(inquiryId, model);

        return "admin/inquiry/detail";
    }

    // ========================================
    // 対応ステータス変更
    // ========================================
    @PostMapping("/{id}/status")
    public String updateStatus(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            @PathVariable("id") Integer inquiryId,
            @Valid @ModelAttribute("inquiryStatusForm") InquiryStatusForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        // ログイン中の管理者ID取得
        Integer adminId = getAdminId(loginUser);

        // 入力エラーがある場合
        if (bindingResult.hasErrors()) {

            setDetailModel(inquiryId, model);

            return "admin/inquiry/detail";
        }

        // ステータス変更・自動対応履歴登録
        try {

            inquiryService.updateStatus(
                    inquiryId, adminId, form);

        } catch (IllegalArgumentException e) {

            bindingResult.reject(
                    "inquiry.status.error",
                    e.getMessage());

            setDetailModel(inquiryId, model);

            return "admin/inquiry/detail";
        }

        // 更新完了メッセージ
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "対応ステータスを更新しました。");

        return "redirect:/admin/inquiries/" + inquiryId;
    }

    // ========================================
    // 対応メモ登録
    // ========================================
    @PostMapping("/{id}/memo")
    public String addMemo(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            @PathVariable("id") Integer inquiryId,
            @Valid @ModelAttribute("inquiryMemoForm") InquiryMemoForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        // ログイン中の管理者ID取得
        Integer adminId = getAdminId(loginUser);

        // 入力エラーがある場合
        if (bindingResult.hasErrors()) {

            setDetailModel(inquiryId, model);

            return "admin/inquiry/detail";
        }

        // 対応メモ登録
        try {

            inquiryService.addMemo(
                    inquiryId, adminId, form);

        } catch (IllegalArgumentException e) {

            bindingResult.reject(
                    "inquiry.memo.error",
                    e.getMessage());

            setDetailModel(inquiryId, model);

            return "admin/inquiry/detail";
        }

        // 登録完了メッセージ
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "対応メモを登録しました。");

        return "redirect:/admin/inquiries/" + inquiryId;
    }

    // ========================================
    // 共通処理：詳細画面の表示情報設定
    // ========================================
    private void setDetailModel(
            Integer inquiryId, Model model) {

        InquiryDetailDto inquiry;

        try {

            inquiry = inquiryService
                    .getInquiryDetail(inquiryId);

        } catch (IllegalArgumentException e) {

            // 存在しないお問い合わせIDの場合
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "お問い合わせ情報が見つかりません");
        }

        // お問い合わせ詳細情報
        model.addAttribute("inquiry", inquiry);

        // 共通サイドバー用の未対応件数
        model.addAttribute("inquiryCount",
                inquiryService.getStatusCount(Inquiry.STATUS_UNHANDLED));

        // ステータス変更フォーム
        // 入力エラー時は入力内容を上書きしない
        if (!model.containsAttribute("inquiryStatusForm")) {

            InquiryStatusForm statusForm = new InquiryStatusForm();

            statusForm.setStatus(inquiry.getStatus());

            model.addAttribute(
                    "inquiryStatusForm", statusForm);
        }

        // 対応メモ登録フォーム
        // 入力エラー時は入力内容を保持
        if (!model.containsAttribute("inquiryMemoForm")) {

            model.addAttribute(
                    "inquiryMemoForm",
                    new InquiryMemoForm());
        }
    }

    // ========================================
    // 共通処理：ログイン管理者ID取得
    // ========================================
    private Integer getAdminId(
            LoginUserDetails loginUser) {

        // 未ログインの場合
        if (loginUser == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED);
        }

        // 管理者以外の場合
        if (loginUser.getRole() != LoginUserDetails.Role.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN);
        }

        return loginUser.getId();
    }
}
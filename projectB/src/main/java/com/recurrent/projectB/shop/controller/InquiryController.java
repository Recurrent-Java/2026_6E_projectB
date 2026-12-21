package com.recurrent.projectB.shop.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.service.InquiryService;
import com.recurrent.projectB.shop.form.InquiryForm;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/inquiry")
@RequiredArgsConstructor
public class InquiryController {

    private final InquiryService inquiryService;

    // ========================================
    // お問い合わせフォーム表示
    // ========================================
    @GetMapping
    public String showForm(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            Model model) {

        // ログイン済み会員であることを確認
        Integer userId = getMemberId(loginUser);

        // 会員情報取得
        User user = inquiryService.getActiveUser(userId);

        // フォームの初期値設定
        InquiryForm form = new InquiryForm();

        // 登録済み電話番号を初期表示
        form.setTel(user.getPhoneNumber());

        model.addAttribute("inquiryForm", form);

        // 画面表示に必要な情報を設定
        setFormModel(userId, model);

        return "shop/inquiry/form";
    }

    // ========================================
    // お問い合わせ登録
    // ========================================
    @PostMapping("/register")
    public String register(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            @Valid @ModelAttribute("inquiryForm") InquiryForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        // ログイン済み会員であることを確認
        Integer userId = getMemberId(loginUser);

        // 入力エラーがある場合
        if (bindingResult.hasErrors()) {

            setFormModel(userId, model);

            return "shop/inquiry/form";
        }

        Integer inquiryId;

        try {

            // お問い合わせをDBへ登録
            inquiryId = inquiryService.registerInquiry(
                    userId, form);

        } catch (IllegalArgumentException e) {

            // 注文情報などに問題がある場合
            bindingResult.reject(
                    "inquiry.error", e.getMessage());

            setFormModel(userId, model);

            return "shop/inquiry/form";
        }

        // 表示用お問い合わせ番号を設定
        redirectAttributes.addFlashAttribute(
                "inquiryNumber",
                String.format(
                        java.util.Locale.ROOT,
                        "Q%08d",
                        inquiryId));

        // お問い合わせ種別を完了画面へ渡す
        redirectAttributes.addFlashAttribute(
                "inquiryType", form.getType());
        
     // お問い合わせ受付日時を完了画面へ渡す
        redirectAttributes.addFlashAttribute(
                "inquiryDate",
                inquiryService.getInquiryDate(inquiryId, userId));

        // 二重送信防止のためリダイレクト
        return "redirect:/inquiry/complete";
    }

    // ========================================
    // お問い合わせ送信完了画面
    // ========================================
    @GetMapping("/complete")
    public String complete(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            Model model) {

        // ログイン済み会員であることを確認
        Integer userId = getMemberId(loginUser);

        User user = inquiryService.getActiveUser(userId);

        // 完了画面への直接アクセスを防止
        if (!model.containsAttribute("inquiryNumber")) {
            return "redirect:/inquiry";
        }

        // 会員情報・共通画面情報を設定
        setMemberModel(user, model);

        return "shop/inquiry/complete";
    }

    //========================================
    //共通処理：会員情報設定
    //========================================
    private void setMemberModel(User user, Model model) {

        // 共通ヘッダー用
        if (!model.containsAttribute("loginName")) {
            model.addAttribute("loginName", user.getName());
        }

        if (!model.containsAttribute("ticketCount")) {
            model.addAttribute("ticketCount", user.getVotingTickets());
        }

        // 会員情報
        model.addAttribute("memberName", user.getName());
        model.addAttribute("memberEmail", user.getEmail());

        // 投票券残枚数
        model.addAttribute("votingTickets", user.getVotingTickets());
    }

    //========================================
    //共通処理：フォーム表示情報設定
    //========================================
    private void setFormModel(Integer userId, Model model) {

        User user = inquiryService.getActiveUser(userId);

        // 共通の会員情報を設定
        setMemberModel(user, model);

        // お問い合わせ種別一覧
        model.addAttribute("inquiryTypes", List.of(
                "商品について",
                "ご注文・配送について",
                "会員登録・ログインについて",
                "投票・ランキングについて",
                "その他"));

        // ログイン中の会員本人の注文履歴
        model.addAttribute(
                "orders",
                inquiryService.getUserOrders(userId));
    }

    // ========================================
    // 共通処理：ログイン会員ID取得
    // ========================================
    private Integer getMemberId(
            LoginUserDetails loginUser) {

        // 未ログインの場合
        if (loginUser == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED);
        }

        // 会員以外の場合
        if (loginUser.getRole() != LoginUserDetails.Role.MEMBER) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN);
        }

        return loginUser.getId();
    }
}
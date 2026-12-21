package com.recurrent.projectB.shop.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectB.service.PasswordResetService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    // パスワード再設定申請画面
    @GetMapping("/password-reset")
    public String showRequestForm() {
        return "shop/password-reset";
    }

    // 再設定URL発行
    @PostMapping("/password-reset")
    public String requestReset(
            @RequestParam("email") String email,
            Model model) {

        Optional<String> token = passwordResetService.createResetToken(email);

        if (token.isPresent()) {

            String resetUrl = "/password-reset/confirm?token="
                    + token.get();

            model.addAttribute("resetUrl", resetUrl);

            model.addAttribute(
                    "successMessage",
                    "パスワード再設定用のURLを発行しました。以下のURLから新しいパスワードを設定してください。");

        } else {

            model.addAttribute(
                    "errorMessage",
                    "入力されたメールアドレスに該当する会員情報がないか、再設定URLを発行できませんでした。");
        }

        return "shop/password-reset";
    }

    // 新しいパスワード入力画面
    @GetMapping("/password-reset/confirm")
    public String showConfirmForm(
            @RequestParam("token") String token,
            Model model) {

        model.addAttribute("token", token);

        return "shop/password-reset-confirm";
    }

    // 新しいパスワードを保存
    @PostMapping("/password-reset/confirm")
    public String confirmReset(
            @RequestParam("token") String token,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            RedirectAttributes redirectAttributes) {

        // パスワードの一致確認
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute(
                    "error", "パスワードが一致しません。");

            return "redirect:/password-reset/confirm?token=" + token;
        }

        // パスワードの強度確認
        if (!newPassword.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$")) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "パスワードは8文字以上で、英大文字・英小文字・数字をそれぞれ1文字以上含めてください。");

            return "redirect:/password-reset/confirm?token=" + token;
        }

        try {
            passwordResetService.resetPassword(token, newPassword);

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/password-reset/confirm?token=" + token;
        }

        redirectAttributes.addFlashAttribute(
                "success", "パスワードを再設定しました。ログインしてください。");

        return "redirect:/login";
    }
}
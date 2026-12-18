
package com.recurrent.projectB.shop.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.recurrent.projectB.service.UserService;
import com.recurrent.projectB.shop.form.UserRegisterForm;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MemberRegisterController {

    private final UserService userService;

    // 会員登録画面表示
    @GetMapping("/register")
    public String registerForm(Model model, HttpServletRequest request) {
        request.getSession(true);

        model.addAttribute("userRegisterForm", new UserRegisterForm());
        return "shop/register";
    }

    // 会員登録処理
    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("userRegisterForm") UserRegisterForm form,
            BindingResult bindingResult) {

        // 入力チェックエラー
        if (bindingResult.hasErrors()) {
            return "shop/register";
        }

        try {
            // 会員登録
            userService.register(form);

        } catch (IllegalArgumentException e) {
            // メールアドレス重複エラー
            bindingResult.rejectValue(
                    "email", "duplicate", e.getMessage());

            return "shop/register";
        }

        // 登録完了後はログイン画面へ
        return "redirect:/login?registered";
    }
}

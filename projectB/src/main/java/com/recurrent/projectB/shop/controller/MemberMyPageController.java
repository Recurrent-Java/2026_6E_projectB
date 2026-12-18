package com.recurrent.projectB.shop.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/mypage")
@RequiredArgsConstructor
public class MemberMyPageController {

    private final UserService userService;

    // ========================================
    // マイページ（会員情報）
    // ========================================
    @GetMapping
    public String index(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            Model model) {

        // ログイン中の会員情報を取得
        User user = userService.getActiveUser(loginUser.getId());

        // 画面表示用データ
        model.addAttribute("member", user);

        return "shop/mypage/index";
    }
}
package com.recurrent.projectB.shop.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/mypage/withdraw")
@RequiredArgsConstructor
public class WithdrawController {

    private final UserService userService;

    // 退会確認画面
    @GetMapping
    public String showWithdraw() {
        return "shop/mypage/withdraw";
    }

    // 退会処理
    @PostMapping
    public String withdraw(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response) {

        try {
            userService.withdraw(loginUser.getId());
        } catch (IllegalStateException e) {
            return "redirect:/mypage/withdraw?error";
        }

        // 退会後はログアウト
        new SecurityContextLogoutHandler()
                .logout(request, response, authentication);

        return "redirect:/login?withdrawn";
    }
}
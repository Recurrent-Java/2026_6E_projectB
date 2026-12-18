
package com.recurrent.projectB.shop.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.service.CartService;
import com.recurrent.projectB.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/mypage")
@RequiredArgsConstructor
public class MemberMyPageController {

    private final UserService userService;
    private final CartService cartService;

    // ========================================
    // マイページ（会員情報）
    // ========================================
    @GetMapping
    public String index(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            Model model) {

        // ログイン中の会員情報を取得
        User user = userService.getActiveUser(loginUser.getId());

        // 氏名から姓を取得（ヘッダー表示用）
        String[] nameParts = user.getName().trim().split("[\\s　]+", 2);
        String loginName = nameParts[0];

        // カート内の商品数量を合計
        int cartCount = cartService.getCartList(loginUser.getId())
                .stream()
                .mapToInt(cart -> cart.getQuantity())
                .sum();

        // 共通ヘッダー用情報
        model.addAttribute("loginName", loginName);
        model.addAttribute("ticketCount", user.getVotingTickets());
        model.addAttribute("cartCount", cartCount);

        // 会員情報
        model.addAttribute("member", user);

        return "shop/mypage/index";
    }
}

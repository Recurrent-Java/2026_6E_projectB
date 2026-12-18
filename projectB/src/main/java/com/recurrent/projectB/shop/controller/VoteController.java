package com.recurrent.projectB.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.common.util.CurrentUser;
import com.recurrent.projectB.service.VoteService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class VoteController {

    private final VoteService voteService;

    // 商品への投票
    @PostMapping("/vote")
    public String vote(
            @RequestParam("productId") Integer productId,
            RedirectAttributes redirectAttributes) {

        // ログイン中の会員情報を取得
        LoginUserDetails loginUser = CurrentUser.get()
                .filter(user -> user.getRole() == LoginUserDetails.Role.MEMBER)
                .orElse(null);

        // 未ログインの場合はログイン画面へ
        if (loginUser == null) {
            return "redirect:/login";
        }

        try {
            // 投票処理
            String productName = voteService.vote(
                    loginUser.getId(), productId);

            // 投票完了メッセージ
            redirectAttributes.addFlashAttribute(
                    "voteMessage",
                    "投票ありがとうございます！" + productName + "に1票");

        } catch (IllegalArgumentException | IllegalStateException e) {

            // 投票できない場合のメッセージ
            redirectAttributes.addFlashAttribute(
                    "voteError", e.getMessage());
        }

        return "redirect:/ranking";
    }
}
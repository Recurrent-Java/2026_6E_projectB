package com.recurrent.projectB.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.common.util.CurrentUser;
import com.recurrent.projectB.repository.VoteRepository.VoteRanking;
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
        @RequestParam(value = "from",
                defaultValue = "ranking") String from,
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
       // 投票処理・最新ランキング情報の取得
        	VoteRanking result = voteService.vote(
        	        loginUser.getId(), productId);

        	// 投票完了メッセージ
        	redirectAttributes.addFlashAttribute(
        	        "voteMessage",
        	        "投票ありがとうございます！ "
        	        + result.getProductName()
        	        + "は現在"
        	        + result.getRankNo()
        	        + "位（"
        	        + String.format("%,d", result.getVoteCount())
        	        + "票）");

        } catch (IllegalArgumentException | IllegalStateException e) {

            // 投票できない場合のメッセージ
            redirectAttributes.addFlashAttribute(
                    "voteError", e.getMessage());
        }

     // 商品詳細画面から投票した場合
        if ("detail".equals(from)) {
            return "redirect:/product/" + productId;
        }

        // 人気ランキング画面から投票した場合
        return "redirect:/ranking";
    }
}
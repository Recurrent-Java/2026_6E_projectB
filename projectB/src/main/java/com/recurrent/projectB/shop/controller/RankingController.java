package com.recurrent.projectB.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.common.util.CurrentUser;
import com.recurrent.projectB.repository.VoteRepository;
import com.recurrent.projectB.service.OrderService;

import lombok.RequiredArgsConstructor;

/**
 * 人気ランキング画面
 */
@Controller
@RequiredArgsConstructor
public class RankingController {

    private final VoteRepository voteRepository;
    private final OrderService orderService;

    /**
     * 人気ランキング一覧を表示
     */
    @GetMapping("/ranking")
    public String ranking(Model model) {

        // 累計投票ランキングを取得
        model.addAttribute(
                "rankings",
                voteRepository.findVoteRanking());

        // ログイン中の会員情報・投票券残数を取得
        CurrentUser.get()
                .filter(user -> user.getRole() == LoginUserDetails.Role.MEMBER)
                .ifPresent(user -> {
                    model.addAttribute("loginName", user.getDisplayName());
                    model.addAttribute("ticketCount",
                            orderService.getVotingTickets(user.getId()));
                });

        // 人気ランキング画面へ遷移
        return "shop/ranking/index";
    }
}
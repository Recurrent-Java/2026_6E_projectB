package com.recurrent.projectB.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.recurrent.projectB.repository.VoteRepository;

import lombok.RequiredArgsConstructor;

/**
 * 人気ランキング画面
 */
@Controller
@RequiredArgsConstructor
public class RankingController {

    private final VoteRepository voteRepository;

    /**
     * 人気ランキング一覧を表示
     */
    @GetMapping("/ranking")
    public String ranking(Model model) {

        // 累計投票ランキングを取得
        model.addAttribute(
                "rankings",
                voteRepository.findVoteRanking());

        // 人気ランキング画面へ遷移
        return "shop/ranking/list";
    }
}
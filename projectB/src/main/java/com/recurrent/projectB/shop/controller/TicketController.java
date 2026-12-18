package com.recurrent.projectB.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.common.util.CurrentUser;
import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * マイページ 投票券残枚数画面
 */
@Controller
@RequiredArgsConstructor
public class TicketController {

    private final UserRepository userRepository;

    /**
     * 投票券残枚数を表示
     */
    @GetMapping("/mypage/ticket")
    public String ticket(Model model) {

        // ログイン中の会員情報を取得
        LoginUserDetails loginUser = CurrentUser.get()
                .filter(user -> user.getRole() == LoginUserDetails.Role.MEMBER)
                .orElse(null);

        if (loginUser == null) {
            return "redirect:/login";
        }

        // DBから最新の会員情報を取得
        User user = userRepository.findById(loginUser.getId())
                .filter(member -> User.STATUS_ACTIVE.equals(member.getStatus()))
                .orElse(null);

        if (user == null) {
            return "redirect:/login";
        }

        // 共通ヘッダー用
        model.addAttribute("loginName", user.getName());
        model.addAttribute("ticketCount", user.getVotingTickets());

        // マイページ共通サイドバー・投票券画面用
        model.addAttribute("memberName", user.getName());
        model.addAttribute("votingTickets", user.getVotingTickets());

        // 投票券画面へ遷移
        return "shop/mypage/ticket";
    }
}
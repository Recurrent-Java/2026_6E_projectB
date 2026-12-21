
package com.recurrent.projectB.admin.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.service.AdminDashboardService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    /**
     * 管理者ダッシュボード
     */
    @GetMapping({ "", "/" })
    public String dashboard(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            Model model) {

        if (loginUser == null
                || loginUser.getRole() != LoginUserDetails.Role.ADMIN) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN);
        }

        // 管理者名
        model.addAttribute(
                "adminName", loginUser.getDisplayName());

        // ダッシュボードの件数
        var data = adminDashboardService.getDashboardData();

        model.addAttribute("dashboard", data);

        // サイドバー用の未対応お問い合わせ件数
        model.addAttribute(
                "inquiryCount", data.getInquiryCount());

        return "admin/dashboard";
    }
}

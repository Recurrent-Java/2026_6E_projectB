package com.recurrent.projectB.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.recurrent.projectB.service.AdminDashboardService;

import lombok.RequiredArgsConstructor;

/**
 * 管理画面ダッシュボード（管理者ログイン後の最初の画面）
 * adminName・inquiryCount は HeaderInfoAdvice が入れる
 */
@Controller
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    @GetMapping("/admin")
    public String showDashboard(Model model) {

        model.addAttribute("summary", adminDashboardService.getSummary());
        model.addAttribute("recentOrders", adminDashboardService.findRecentOrders(8));

        return "admin/dashboard";
    }
}
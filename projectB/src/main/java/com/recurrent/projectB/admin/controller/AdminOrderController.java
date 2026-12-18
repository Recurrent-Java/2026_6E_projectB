package com.recurrent.projectB.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.recurrent.projectB.common.util.CurrentUser;
import com.recurrent.projectB.service.AdminOrderService;

import lombok.RequiredArgsConstructor;

/**
 * 管理者側の注文管理
 */
@Controller
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    /**
     * 注文一覧画面を表示
     */
    @GetMapping
    public String list(Model model) {

        // ログイン中の管理者名を取得
        CurrentUser.get().ifPresent(user -> {
            model.addAttribute("adminName", user.getDisplayName());
        });

        // 注文一覧を取得
        model.addAttribute(
                "orders",
                adminOrderService.getOrderList());

        // 注文一覧画面へ遷移
        return "admin/orders/list";
    }
}
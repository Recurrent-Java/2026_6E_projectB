package com.recurrent.projectB.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
        return "admin/order/list";
    }
    
    /**
     * 注文状況を変更
     */
    @PostMapping("/status")
    public String updateStatus(
            @RequestParam("orderId") Integer orderId,
            @RequestParam("status") String status,
            RedirectAttributes redirectAttributes) {

        boolean updated;

        switch (status) {

            // 発送準備中に変更
            case "発送準備中":
                updated = adminOrderService.prepareOrder(orderId);
                break;

            // 発送済みに変更・投票券付与
            case "発送済み":
                updated = adminOrderService.shipOrder(orderId);
                break;

            // 管理者によるキャンセル
            case "キャンセル":
                updated = adminOrderService.cancelOrderByAdmin(orderId);
                break;

            default:
                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "不正な注文状況です。");

                return "redirect:/admin/orders";
        }

        // 更新結果のメッセージ
        if (updated) {
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "注文状況を変更しました。");
        } else {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "注文状況を変更できませんでした。現在の注文状況を確認してください。");
        }

        return "redirect:/admin/orders";
    }
}
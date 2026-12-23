package com.recurrent.projectB.admin.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectB.admin.dto.AdminUserListDto;
import com.recurrent.projectB.service.AdminUserService;

import lombok.RequiredArgsConstructor;

/**
 * 管理者側の会員管理画面
 */
@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

 // ========================================
 // 会員一覧・検索画面
 // ========================================

 @GetMapping
 public String userList(
         @RequestParam(required = false) String keyword,
         @RequestParam(required = false) String status,
         Model model) {

     List<AdminUserListDto> users =
             adminUserService.searchUsers(keyword, status);

     model.addAttribute("users", users);
     model.addAttribute("keyword", keyword);
     model.addAttribute("status", status);
     model.addAttribute("resultCount", users.size());
     model.addAttribute("totalCount",
             adminUserService.getTotalCount());

     return "admin/user/list";
 }

    // ========================================
    // 管理者による会員削除
    // ========================================
    @PostMapping("/delete")
    public String deleteUser(
            @RequestParam Integer userId,
            RedirectAttributes redirectAttributes) {

        try {

            // 会員を論理削除
            String name =
                    adminUserService.deleteUser(userId);

            // 削除完了メッセージ
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "会員「" + name + "」を削除しました");

        } catch (IllegalArgumentException
                | IllegalStateException e) {

            // 削除できなかった場合
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/admin/users";
    }
}
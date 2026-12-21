
package com.recurrent.projectB.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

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

    /**
     * 会員一覧画面
     */
    @GetMapping
    public String userList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            Model model) {

        model.addAttribute(
                "users",
                adminUserService.searchUsers(keyword, status));

        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);

        return "admin/user/list";
    }
}

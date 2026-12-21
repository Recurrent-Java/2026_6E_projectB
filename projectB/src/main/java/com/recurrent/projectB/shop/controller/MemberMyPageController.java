package com.recurrent.projectB.shop.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.service.UserService;
import com.recurrent.projectB.shop.form.UserEditForm;

import lombok.RequiredArgsConstructor;

/*
 * ヘッダー・マイページ左メニューの loginName / ticketCount / cartCount は
 * common/config/HeaderInfoAdvice が全画面に自動で入れるため、ここでは入れない
 */
@Controller
@RequestMapping("/mypage")
@RequiredArgsConstructor
public class MemberMyPageController {

    private final UserService userService;

    // ========================================
    // マイページ（会員情報）
    // ========================================
    @GetMapping
    public String index(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            Model model) {

        User user = userService.getActiveUser(loginUser.getId());

        model.addAttribute("member", user);

        return "shop/mypage/index";
    }

    // ========================================
    // 会員情報編集画面
    // ========================================
    @GetMapping("/edit")
    public String edit(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            Model model) {

        User user = userService.getActiveUser(loginUser.getId());

        UserEditForm form = new UserEditForm();
        form.setName(user.getName());
        form.setEmail(user.getEmail());
        form.setPhoneNumber(user.getPhoneNumber());
        form.setPostalCode(user.getPostalCode());
        form.setAddress(user.getAddress());

        model.addAttribute("userEditForm", form);

        return "shop/mypage/edit";
    }

    // ========================================
    // 会員情報更新
    // ========================================
    @PostMapping("/edit")
    public String update(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            @Validated UserEditForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        // 退会済みなど、有効な会員でなければここで止める
        userService.getActiveUser(loginUser.getId());

        // 入力チェックエラー
        if (bindingResult.hasErrors()) {
            return "shop/mypage/edit";
        }

        try {
            userService.updateUser(loginUser.getId(), form);
        } catch (IllegalArgumentException e) {
            bindingResult.rejectValue("email", "duplicate", e.getMessage());
            return "shop/mypage/edit";
        }

        // 移動先の画面の下に通知（トースト）を表示する（fragments/shop.html の footer）
        redirectAttributes.addFlashAttribute(
                "toast", "会員情報を更新しました");

        return "redirect:/mypage";
    }
}
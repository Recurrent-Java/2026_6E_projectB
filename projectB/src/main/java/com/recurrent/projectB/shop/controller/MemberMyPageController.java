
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
import com.recurrent.projectB.service.CartService;
import com.recurrent.projectB.service.UserService;
import com.recurrent.projectB.shop.form.UserEditForm;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/mypage")
@RequiredArgsConstructor
public class MemberMyPageController {

    private final UserService userService;
    private final CartService cartService;

    // ========================================
    // 共通ヘッダー情報
    // ========================================
    private void addHeaderInfo(
            Integer userId,
            User user,
            Model model) {

        String[] nameParts = user.getName().trim().split("[\\s　]+", 2);

        int cartCount = cartService.getCartList(userId)
                .stream()
                .mapToInt(cart -> cart.getQuantity())
                .sum();

        model.addAttribute("loginName", nameParts[0]);
        model.addAttribute("ticketCount", user.getVotingTickets());
        model.addAttribute("cartCount", cartCount);
    }

    // ========================================
    // マイページ（会員情報）
    // ========================================
    @GetMapping
    public String index(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            Model model) {

        User user = userService.getActiveUser(loginUser.getId());

        addHeaderInfo(loginUser.getId(), user, model);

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

        addHeaderInfo(loginUser.getId(), user, model);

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
            Model model,
            RedirectAttributes redirectAttributes) {

        User user = userService.getActiveUser(loginUser.getId());

        // 入力チェックエラー
        if (bindingResult.hasErrors()) {
            addHeaderInfo(loginUser.getId(), user, model);
            return "shop/mypage/edit";
        }

        try {
            userService.updateUser(loginUser.getId(), form);
        } catch (IllegalArgumentException e) {
            bindingResult.rejectValue("email", "duplicate", e.getMessage());
            addHeaderInfo(loginUser.getId(), user, model);
            return "shop/mypage/edit";
        }

        redirectAttributes.addFlashAttribute(
                "message", "会員情報を更新しました");

        return "redirect:/mypage";
    }
}

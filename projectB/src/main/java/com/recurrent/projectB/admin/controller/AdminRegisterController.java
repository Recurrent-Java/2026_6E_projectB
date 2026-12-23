package com.recurrent.projectB.admin.controller;

import java.util.Map;
import java.util.Objects;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.RequestContextUtils;

import com.recurrent.projectB.admin.form.AdminDeleteForm;
import com.recurrent.projectB.admin.form.AdminEditForm;
import com.recurrent.projectB.admin.form.AdminRegisterForm;
import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.service.AdminService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin/register")
@RequiredArgsConstructor
public class AdminRegisterController {

    private final AdminService adminService;

    // ========================================
    // 管理者一覧・登録画面
    // ========================================

    @GetMapping
    public String index(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            Model model) {

        Integer currentAdminId = loginUser.getId();

        model.addAttribute(
                "admins",
                adminService.findAllAdmins(currentAdminId));

        model.addAttribute(
                "currentAdminId", currentAdminId);

        model.addAttribute(
                "currentAdminName",
                adminService.getAdmin(currentAdminId).getUsername());

        if (!model.containsAttribute("registerForm")) {
            model.addAttribute(
                    "registerForm", new AdminRegisterForm());
        }

        if (!model.containsAttribute("editForm")) {
            model.addAttribute(
                    "editForm", new AdminEditForm());
        }

        if (!model.containsAttribute("deleteForm")) {
            model.addAttribute(
                    "deleteForm", new AdminDeleteForm());
        }

        return "admin/register";
    }

    // ========================================
    // 管理者の新規登録
    // ========================================

    @PostMapping
    public String register(
            @Valid @ModelAttribute("registerForm") AdminRegisterForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal LoginUserDetails loginUser,
            RedirectAttributes redirectAttributes) {

        try {

            if (bindingResult.hasErrors()) {
                throw new IllegalArgumentException(
                        bindingResult.getAllErrors()
                                .get(0).getDefaultMessage());
            }

            String username = adminService.register(form, loginUser.getId());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "管理者「" + username + "」を登録しました");

        } catch (IllegalArgumentException e) {

            setRegisterError(
                    form, e.getMessage(), redirectAttributes);

        } catch (DataIntegrityViolationException e) {

            setRegisterError(
                    form,
                    "管理者を登録できませんでした。ユーザー名をご確認ください。",
                    redirectAttributes);
        }

        return "redirect:/admin/register";
    }

    // ========================================
    // 管理者情報の編集
    // ========================================

    @PostMapping(value = "/edit", produces = "application/json")
    public ResponseEntity<Map<String, String>> edit(
            @Valid @ModelAttribute("editForm") AdminEditForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal LoginUserDetails loginUser,
            HttpServletRequest request,
            HttpServletResponse response) {

        try {

            // 入力条件の確認
            if (bindingResult.hasErrors()) {

                throw new IllegalArgumentException(
                        bindingResult.getAllErrors()
                                .get(0).getDefaultMessage());
            }

            // 管理者情報の更新
            String username = adminService.update(form, loginUser.getId());

            // 自分自身を編集した場合は再ログイン
            if (Objects.equals(
                    form.getAdminId(), loginUser.getId())) {

                new SecurityContextLogoutHandler().logout(
                        request,
                        response,
                        SecurityContextHolder.getContext()
                                .getAuthentication());

                return ResponseEntity.ok(
                        Map.of(
                                "redirectUrl",
                                request.getContextPath()
                                        + "/admin/login?updated"));
            }

            // 更新成功時の遷移先
            String redirectUrl = request.getContextPath() + "/admin/register";

            // 共通トーストに更新完了メッセージを渡す
            RequestContextUtils.getOutputFlashMap(request)
                    .put(
                            "successMessage",
                            "管理者「" + username + "」を更新しました");

            RequestContextUtils.saveOutputFlashMap(
                    redirectUrl, request, response);

            return ResponseEntity.ok(
                    Map.of("redirectUrl", redirectUrl));

        } catch (IllegalArgumentException e) {

            // 入力エラー・本人確認エラー
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));

        } catch (DataIntegrityViolationException e) {

            // DB更新エラー
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "管理者情報を更新できませんでした。ユーザー名をご確認ください。"));
        }
    }

    // ========================================
    // 管理者の削除
    // ========================================

    @PostMapping("/delete")
    public String delete(
            @Valid @ModelAttribute("deleteForm") AdminDeleteForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal LoginUserDetails loginUser,
            RedirectAttributes redirectAttributes) {

        try {

            if (bindingResult.hasErrors()) {
                throw new IllegalArgumentException(
                        bindingResult.getAllErrors()
                                .get(0).getDefaultMessage());
            }

            String username = adminService.delete(form, loginUser.getId());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "管理者「" + username + "」を削除しました");

        } catch (IllegalArgumentException e) {

            form.setCurrentPassword(null);

            redirectAttributes.addFlashAttribute(
                    "deleteForm", form);

            redirectAttributes.addFlashAttribute(
                    "deleteError", e.getMessage());

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "管理者を削除できませんでした。");
        }

        return "redirect:/admin/register";
    }

    // ========================================
    // 新規登録エラー時の共通処理
    // ========================================

    private void setRegisterError(
            AdminRegisterForm form,
            String message,
            RedirectAttributes redirectAttributes) {

        // パスワード情報は保持しない
        form.setPassword(null);
        form.setConfirmPassword(null);
        form.setCurrentPassword(null);

        redirectAttributes.addFlashAttribute(
                "registerForm", form);

        redirectAttributes.addFlashAttribute(
                "registerError", message);
    }

}
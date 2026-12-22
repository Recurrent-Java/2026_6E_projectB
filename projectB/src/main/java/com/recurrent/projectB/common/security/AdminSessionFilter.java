package com.recurrent.projectB.common.security;

import java.io.IOException;
import java.util.Objects;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import com.recurrent.projectB.entity.Admin;
import com.recurrent.projectB.repository.AdminRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AdminSessionFilter extends OncePerRequestFilter {

    private final AdminRepository adminRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // ========================================
        // 現在の認証情報を取得
        // ========================================

        Authentication authentication =
                SecurityContextHolder.getContext()
                    .getAuthentication();

        // 管理者としてログインしている場合のみ確認
        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal()
                    instanceof LoginUserDetails loginUser
                && loginUser.getRole()
                    == LoginUserDetails.Role.ADMIN) {

            // ========================================
            // DBから現在の管理者情報を取得
            // ========================================

            Admin admin = adminRepository
                    .findById(loginUser.getId())
                    .orElse(null);

            // ========================================
            // 管理者の有効性を確認
            // ========================================

            boolean valid = admin != null

                    // ユーザー名が変更されていないか
                    && Objects.equals(
                        admin.getUsername(),
                        loginUser.getUsername())

                    // 認証情報の識別値が存在するか
                    && loginUser.getCredentialFingerprint() != null

                    // パスワードが変更されていないか
                    && Objects.equals(
                        LoginUserDetails.createCredentialFingerprint(
                            admin.getPasswordHash()),
                        loginUser.getCredentialFingerprint());

            // ========================================
            // 無効な管理者はログアウト
            // ========================================

            if (!valid) {

                new SecurityContextLogoutHandler().logout(
                        request,
                        response,
                        authentication);

                response.sendRedirect(
                        request.getContextPath()
                            + "/admin/login?sessionInvalid");

                return;
            }
        }

        // ========================================
        // 問題がなければ通常の処理を継続
        // ========================================

        filterChain.doFilter(request, response);
    }
}
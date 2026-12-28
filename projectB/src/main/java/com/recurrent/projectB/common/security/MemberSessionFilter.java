package com.recurrent.projectB.common.security;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * 会員のセッション有効性チェック（AdminSessionFilter の会員版）
 *
 * ログイン中の会員が管理者に削除された（退会済みになった）場合に、
 * 次に画面を開いたときにログアウトさせ、ログイン画面へ戻す。
 */
@RequiredArgsConstructor
public class MemberSessionFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // ========================================
        // 現在の認証情報を取得
        // ========================================

        Authentication authentication = SecurityContextHolder.getContext()
                .getAuthentication();

        // 会員としてログインしている場合のみ確認
        // （CSS・JavaScript・画像の読み込みでは確認しない）
        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof LoginUserDetails loginUser
                && loginUser.getRole() == LoginUserDetails.Role.MEMBER
                && !isStaticResource(request)) {

            // ========================================
            // DBから現在の会員情報を取得
            // ========================================

            User user = userRepository
                    .findById(loginUser.getId())
                    .orElse(null);

            // ========================================
            // 有効な会員でなければログアウト
            // ========================================

            if (user == null
                    || !User.STATUS_ACTIVE.equals(user.getStatus())) {

                new SecurityContextLogoutHandler().logout(
                        request,
                        response,
                        authentication);

                response.sendRedirect(
                        request.getContextPath()
                                + "/login?sessionInvalid");

                return;
            }
        }

        // ========================================
        // 問題がなければ通常の処理を継続
        // ========================================

        filterChain.doFilter(request, response);
    }

    // CSS・JavaScript・画像などのファイルかどうか
    private boolean isStaticResource(HttpServletRequest request) {

        return request.getRequestURI().matches(
                ".*\\.(css|js|png|jpg|jpeg|gif|svg|webp|ico|map)$");
    }
}
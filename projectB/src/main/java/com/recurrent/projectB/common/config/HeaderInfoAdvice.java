package com.recurrent.projectB.common.config;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

/**
 * ヘッダー・上部バーに出す値を、全画面の Model に入れる
 *
 * ショップ画面（/admin 以外）… ログイン中の会員
 *   loginName   … 会員の氏名（例：山田 花子）→「山田 花子様 ログイン中」
 *   ticketCount … 投票券の枚数
 *   cartCount   … カートに入っている商品の数量の合計
 * 管理画面（/admin から始まるURL）… ログイン中の管理者
 *   adminName   … 管理者のユーザー名
 *
 * 未ログインのときは何も入れない（ヘッダーは「ログイン」「新規会員登録」を表示する）
 */
@ControllerAdvice
@RequiredArgsConstructor
public class HeaderInfoAdvice {

    private final JdbcTemplate jdbcTemplate;

    @ModelAttribute
    public void addHeaderInfo(Model model, HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return;
        }

        // ログインに使ったID（会員：メールアドレス／管理者：ユーザー名）
        String loginId = auth.getName();

        // 管理画面
        if (request.getRequestURI().startsWith(request.getContextPath() + "/admin")) {
            model.addAttribute("adminName", loginId);
            return;
        }

        // ショップ画面：ログイン中の会員（退会済みは除く）
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT user_id, name, voting_tickets FROM users WHERE email = ? AND status = '有効'",
                loginId);
        if (rows.isEmpty()) {
            return;
        }
        Map<String, Object> user = rows.get(0);
        int userId = ((Number) user.get("user_id")).intValue();

        Integer cartCount = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(quantity), 0) FROM carts WHERE user_id = ?",
                Integer.class, userId);

        model.addAttribute("loginName", user.get("name"));
        model.addAttribute("ticketCount", ((Number) user.get("voting_tickets")).intValue());
        model.addAttribute("cartCount", cartCount);
    }
}

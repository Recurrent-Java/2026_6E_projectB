package com.recurrent.projectB.common.config;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.recurrent.projectB.common.security.LoginUserDetails;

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
 *
 * グローバルナビのプルダウン（ショップ画面のみ・ログインに関係なく入れる）
 *   megaRegions    … 6地方の名前・商品数・写真
 *   megaCategories … カテゴリの名前・商品数・写真
 */
@ControllerAdvice
@RequiredArgsConstructor
public class HeaderInfoAdvice {

    private final JdbcTemplate jdbcTemplate;

    /**
     * グローバルナビのプルダウン（メガメニュー）に出す1件
     *   id           … 地方ID／カテゴリID
     *   name         … 地方名／カテゴリ名
     *   productCount … 販売中の商品数
     *   imageUrl     … カードの写真（販売中の商品の画像。おすすめ商品を優先。なければ null）
     */
    public record MegaItem(int id, String name, int productCount, String imageUrl) {
    }

    /**
     * プルダウンの中身を、ショップ画面の Model に入れる（ログインしていなくても入れる）
     *   megaRegions    … 6地方（地域からスイーツを探す）
     *   megaCategories … カテゴリ（スイーツの種類から探す）
     */
    @ModelAttribute
    public void addMegaMenu(Model model, HttpServletRequest request) {
        if (request.getRequestURI().startsWith(request.getContextPath() + "/admin")) {
            return;
        }

        List<MegaItem> regions = jdbcTemplate.query("""
                SELECT r.region_id AS id, r.name,
                       COUNT(p.product_id) AS product_count,
                       (SELECT p2.image_url FROM products p2
                          JOIN prefectures f2 ON f2.prefecture_id = p2.prefecture_id
                         WHERE f2.region_id = r.region_id AND p2.sales_status = '販売中'
                         ORDER BY p2.is_recommended DESC, p2.product_id
                         LIMIT 1) AS image_url
                FROM regions r
                LEFT JOIN prefectures f ON f.region_id = r.region_id
                LEFT JOIN products p ON p.prefecture_id = f.prefecture_id AND p.sales_status = '販売中'
                GROUP BY r.region_id, r.name
                ORDER BY r.region_id
                """,
                (rs, i) -> new MegaItem(rs.getInt("id"), rs.getString("name"),
                        rs.getInt("product_count"), rs.getString("image_url")));

        List<MegaItem> categories = jdbcTemplate.query("""
                SELECT c.category_id AS id, c.name,
                       COUNT(p.product_id) AS product_count,
                       (SELECT p2.image_url FROM products p2
                         WHERE p2.category_id = c.category_id AND p2.sales_status = '販売中'
                         ORDER BY p2.is_recommended DESC, p2.product_id
                         LIMIT 1) AS image_url
                FROM categories c
                LEFT JOIN products p ON p.category_id = c.category_id AND p.sales_status = '販売中'
                GROUP BY c.category_id, c.name
                ORDER BY c.category_id
                """,
                (rs, i) -> new MegaItem(rs.getInt("id"), rs.getString("name"),
                        rs.getInt("product_count"), rs.getString("image_url")));

        model.addAttribute("megaRegions", regions);
        model.addAttribute("megaCategories", categories);
    }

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

            // 未対応のお問い合わせ件数を取得
            Integer inquiryCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM inquiries WHERE status = '未対応'",
                    Integer.class);

            model.addAttribute("inquiryCount", inquiryCount);

            return;
        }

        // ショップ画面：ログイン中の会員（退会済みは除く）
        // メールアドレスを変更しても表示できるように、会員IDで探す
        if (!(auth.getPrincipal() instanceof LoginUserDetails loginUser)
                || loginUser.getRole() != LoginUserDetails.Role.MEMBER) {
            return;
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT user_id, name, voting_tickets FROM users WHERE user_id = ? AND status = '有効'",
                loginUser.getId());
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
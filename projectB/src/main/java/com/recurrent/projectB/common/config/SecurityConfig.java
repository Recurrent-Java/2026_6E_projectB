package com.recurrent.projectB.common.config;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.SessionFlashMapManager;

import com.recurrent.projectB.common.security.AdminSessionFilter;
import com.recurrent.projectB.common.security.AdminUserDetailsService;
import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.common.security.MemberSessionFilter;
import com.recurrent.projectB.common.security.MemberUserDetailsService;
import com.recurrent.projectB.repository.AdminRepository;
import com.recurrent.projectB.repository.UserRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** パスワードのハッシュ化方式（BCrypt） */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** 認証の仕組みを作る共通メソッド */
    private AuthenticationManager authenticationManager(UserDetailsService uds, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(uds);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

    /**
     * ログイン後に戻る先として覚えるURL
     * ・画面（GET）のURLだけを覚える
     * ・CSS・JavaScript・画像は覚えない（ログイン後に CSS の中身が表示されるのを防ぐ）
     */
    private HttpSessionRequestCache pageOnlyRequestCache() {
        HttpSessionRequestCache cache = new HttpSessionRequestCache();
        cache.setRequestMatcher(request -> "GET".equals(request.getMethod())
                && !request.getRequestURI().matches(
                        ".*\\.(css|js|png|jpg|jpeg|gif|svg|webp|ico|map)$"));
        return cache;
    }

    /**
     * 移動先の画面に通知（トースト）を1回だけ出す
     * （Controller の redirectAttributes.addFlashAttribute("toast", ...) と同じ仕組み。
     *   footer の .toast に表示される）
     */
    private static void addToast(HttpServletRequest request, HttpServletResponse response, String message) {
        FlashMap flashMap = new FlashMap();
        flashMap.put("toast", message);
        new SessionFlashMapManager().saveOutputFlashMap(flashMap, request, response);
    }

    /**
     * ログイン時の通知の文言
     * 氏名の最初の部分（苗字）を使う：「山田 花子」→「ログインしました。ようこそ、山田様」
     * 氏名が取れないときは「ログインしました」だけにする
     */
    private static String loginMessage(Authentication authentication) {
        if (authentication.getPrincipal() instanceof LoginUserDetails user
                && user.getDisplayName() != null
                && !user.getDisplayName().isBlank()) {
            String familyName = user.getDisplayName().trim().split("[\\s　]+")[0];
            return "ログインしました。ようこそ、" + familyName + "様";
        }
        return "ログインしました";
    }

    /**
     * 会員ログイン成功時
     * ・「ログインしました。ようこそ、〇〇様」の通知を出す
     * ・ログイン前に開こうとした画面があればそこへ、なければトップへ
     */
    private SavedRequestAwareAuthenticationSuccessHandler memberLoginSuccessHandler() {
        SavedRequestAwareAuthenticationSuccessHandler handler = new SavedRequestAwareAuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                    Authentication authentication) throws IOException, ServletException {
                addToast(request, response, loginMessage(authentication));
                super.onAuthenticationSuccess(request, response, authentication);
            }
        };
        handler.setDefaultTargetUrl("/");
        handler.setRequestCache(pageOnlyRequestCache());
        return handler;
    }

    /** 管理者側（/admin/ で始まるURL） */
    @Bean
    @Order(1)
    public SecurityFilterChain adminFilterChain(HttpSecurity http,
            AdminUserDetailsService adminUds, PasswordEncoder encoder,
            AdminRepository adminRepository) throws Exception {
        http
                .securityMatcher("/admin/**")
                .authenticationManager(authenticationManager(adminUds, encoder))
                // 管理者のセッション有効性チェック
                .addFilterBefore(
                        new AdminSessionFilter(adminRepository),
                        AuthorizationFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin/login", "/admin/css/**").permitAll()
                        .anyRequest().hasRole("ADMIN"))
                .requestCache(cache -> cache.requestCache(pageOnlyRequestCache()))
                .formLogin(form -> form
                        .loginPage("/admin/login")
                        .loginProcessingUrl("/admin/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        // ログイン後は管理者ダッシュボードへ
                        .defaultSuccessUrl("/admin", true)
                        .failureUrl("/admin/login?error"))
                .logout(logout -> logout
                        .logoutUrl("/admin/logout")
                        .logoutSuccessUrl("/admin/login?logout"));

        return http.build();
    }

    /** 会員側（管理者側以外のすべてのURL） */
    @Bean
    @Order(2)
    public SecurityFilterChain memberFilterChain(HttpSecurity http,
            MemberUserDetailsService memberUds, PasswordEncoder encoder,
            UserRepository userRepository) throws Exception {
        http
                .authenticationManager(authenticationManager(memberUds, encoder))
                // 会員のセッション有効性チェック（削除された会員はログアウト）
                .addFilterBefore(
                        new MemberSessionFilter(userRepository),
                        AuthorizationFilter.class)
                .authorizeHttpRequests(auth -> auth
                        // CSS・JavaScript・画像はログイン不要
                        .requestMatchers(
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/common/**",
                                "/shop/css/**",
                                "/shop/js/**",
                                "/shop/images/**")
                        .permitAll()

                        // ログインが必要なURL
                        .requestMatchers(
                                "/mypage/**",
                                "/cart/**",
                                "/order/**",
                                "/orders/**",
                                "/vote/**",
                                "/withdraw/**",
                                "/inquiry/**")
                        .hasRole("MEMBER")

                        // その他は誰でも閲覧可能
                        .anyRequest().permitAll())
                .requestCache(cache -> cache.requestCache(pageOnlyRequestCache()))
                // 画面を送り始める前にセッションを作る
                // （ログイン前でも、ページ途中の th:action のフォームでエラーにならないように）
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.ALWAYS))
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        // ログイン成功時に「ログインしました。ようこそ、〇〇様」の通知を出す
                        .successHandler(memberLoginSuccessHandler())
                        .failureUrl("/login?error"))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        // ログアウト後はトップへ戻り、「ログアウトしました」の通知を出す
                        .logoutSuccessHandler((request, response, authentication) -> {
                            addToast(request, response, "ログアウトしました");
                            response.sendRedirect(request.getContextPath() + "/");
                        }));

        return http.build();
    }
}
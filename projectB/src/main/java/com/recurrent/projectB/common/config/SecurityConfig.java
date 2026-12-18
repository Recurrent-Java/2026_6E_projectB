package com.recurrent.projectB.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.recurrent.projectB.common.security.AdminUserDetailsService;
import com.recurrent.projectB.common.security.MemberUserDetailsService;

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

    /** 管理者側（/admin/ で始まるURL） */
    @Bean
    @Order(1)
    public SecurityFilterChain adminFilterChain(HttpSecurity http,
            AdminUserDetailsService adminUds, PasswordEncoder encoder) throws Exception {
        http
            .securityMatcher("/admin/**")
            .authenticationManager(authenticationManager(adminUds, encoder))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/admin/login", "/admin/css/**").permitAll()
                .anyRequest().hasRole("ADMIN"))
            .formLogin(form -> form
                .loginPage("/admin/login")
                .loginProcessingUrl("/admin/login")
                .usernameParameter("username")
                .passwordParameter("password")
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
            MemberUserDetailsService memberUds, PasswordEncoder encoder) throws Exception {
        http
            .authenticationManager(authenticationManager(memberUds, encoder))
            .authorizeHttpRequests(auth -> auth
                // ログインが必要なURL（URL名は他の担当の画面に合わせて、あとで修正する）
                .requestMatchers("/mypage/**", "/cart/**", "/orders/**",
                                 "/withdraw/**", "/inquiry/**").hasRole("MEMBER")
                // 上記以外は今は誰でも見られる（他の担当の画面確認を止めないため）
                .anyRequest().permitAll())
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/")
                .failureUrl("/login?error"))
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/"));
        return http.build();
    }
}
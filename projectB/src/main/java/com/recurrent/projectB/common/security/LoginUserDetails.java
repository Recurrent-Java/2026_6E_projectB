package com.recurrent.projectB.common.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.Getter;

@Getter
public class LoginUserDetails implements UserDetails, CredentialsContainer {

    public enum Role { MEMBER, ADMIN }

    private final Integer id;          // 会員ID or 管理者ID
    private final String displayName;  // 会員=氏名、管理者=username
    private final String loginId;      // 会員=メール、管理者=username
    private String passwordHash;
    private final Role role;

    public LoginUserDetails(Integer id, String displayName, String loginId,
                            String passwordHash, Role role) {
        this.id = id;
        this.displayName = displayName;
        this.loginId = loginId;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return loginId;
    }

    /** ログイン後、パスワードのハッシュをメモリ上から消す */
    @Override
    public void eraseCredentials() {
        this.passwordHash = null;
    }
}
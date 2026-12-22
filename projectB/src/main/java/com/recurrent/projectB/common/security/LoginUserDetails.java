package com.recurrent.projectB.common.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collection;
import java.util.HexFormat;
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

    // 管理者の認証情報変更検知用
    private final String credentialFingerprint;

    public LoginUserDetails(Integer id, String displayName, String loginId,
                            String passwordHash, Role role) {
        this.id = id;
        this.displayName = displayName;
        this.loginId = loginId;
        this.passwordHash = passwordHash;
        this.role = role;

        // 管理者の場合のみ変更検知用の識別値を生成
        this.credentialFingerprint =
                role == Role.ADMIN
                    ? createCredentialFingerprint(passwordHash)
                    : null;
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

    /**
     * 管理者の認証情報変更を検知するための識別値を生成
     */
    public static String createCredentialFingerprint(String passwordHash) {

        if (passwordHash == null) {
            return null;
        }

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    passwordHash.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "認証情報の識別値を生成できませんでした。", e);
        }
    }
}
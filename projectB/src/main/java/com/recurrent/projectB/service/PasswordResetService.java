
package com.recurrent.projectB.service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.entity.PasswordResetToken;
import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.repository.PasswordResetTokenRepository;
import com.recurrent.projectB.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private static final int TOKEN_VALID_MINUTES = 30;

    private final SecureRandom secureRandom = new SecureRandom();

    // ========================================
    // パスワード再設定トークン発行
    // ========================================
    @Transactional
    public Optional<String> createResetToken(String email) {

        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            return Optional.empty();
        }

        User user = optionalUser.get();

        if (!User.STATUS_ACTIVE.equals(user.getStatus())) {
            return Optional.empty();
        }

        // 既存の未使用トークンを無効化
        List<PasswordResetToken> existingTokens = tokenRepository.findByUserUserIdAndUsedAtIsNull(user.getUserId());

        LocalDateTime now = LocalDateTime.now();

        for (PasswordResetToken existingToken : existingTokens) {
            existingToken.setUsedAt(now);
        }

        tokenRepository.saveAll(existingTokens);

        // ランダムなトークンを生成
        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(tokenBytes);

        // DBにはハッシュ値を保存
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setTokenHash(hashToken(rawToken));
        resetToken.setExpiresAt(now.plusMinutes(TOKEN_VALID_MINUTES));
        resetToken.setUsedAt(null);

        tokenRepository.save(resetToken);

        // 開発用に画面へ表示するため、平文トークンを返す
        return Optional.of(rawToken);
    }

    // ========================================
    // トークンの有効性確認
    // ========================================
    @Transactional(readOnly = true)
    public void validateResetToken(String rawToken) {

        findValidResetToken(rawToken);
    }

    // ========================================
    // トークン検証・パスワード再設定
    // ========================================
    @Transactional
    public void resetPassword(String rawToken, String newPassword) {

        PasswordResetToken resetToken = findValidResetToken(rawToken);

        User user = resetToken.getUser();

        // 新しいパスワードをハッシュ化して保存
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // トークンを使用済みにする
        resetToken.setUsedAt(LocalDateTime.now());
        tokenRepository.save(resetToken);
    }

    // ========================================
    // 有効なトークンを取得する共通処理
    // ========================================
    private PasswordResetToken findValidResetToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetToken = tokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "無効な再設定URLです。"));

        if (resetToken.getUsedAt() != null) {
            throw new IllegalArgumentException(
                    "この再設定URLは既に使用されています。");
        }

        if (!resetToken.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "再設定URLの有効期限が切れています。");
        }

        User user = resetToken.getUser();

        if (!User.STATUS_ACTIVE.equals(user.getStatus())) {
            throw new IllegalArgumentException(
                    "有効な会員ではありません。");
        }

        return resetToken;
    }

    // ========================================
    // トークンのハッシュ化
    // ========================================
    private String hashToken(String rawToken) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "トークンのハッシュ化に失敗しました。", e);
        }
    }
}

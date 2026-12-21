package com.recurrent.projectB.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectB.entity.PasswordResetToken;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Integer> {

    // トークンのハッシュ値から検索
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    // 会員に紐づく未使用トークンをすべて検索
    List<PasswordResetToken> findByUserUserIdAndUsedAtIsNull(Integer userId);
}
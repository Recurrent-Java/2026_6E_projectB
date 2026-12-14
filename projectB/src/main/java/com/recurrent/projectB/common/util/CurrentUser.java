package com.recurrent.projectB.common.util;

import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.recurrent.projectB.common.security.LoginUserDetails;

public final class CurrentUser {

    private CurrentUser() {
    }

    /** ログイン中の会員・管理者。未ログインなら empty */
    public static Optional<LoginUserDetails> get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUserDetails user) {
            return Optional.of(user);
        }
        return Optional.empty();
    }
}
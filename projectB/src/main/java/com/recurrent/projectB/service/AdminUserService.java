
package com.recurrent.projectB.service;

import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * 管理者側の会員管理
 */
@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository;

    /**
     * 全会員を取得
     */
    @Transactional(readOnly = true)
    public List<User> findAllUsers() {

        return userRepository.findAll(
                Sort.by(Sort.Direction.DESC, "userId"));
    }

    /**
     * 会員を検索
     */
    @Transactional(readOnly = true)
    public List<User> searchUsers(String keyword, String status) {

        List<User> users = findAllUsers();

        // 氏名・メールアドレスで検索
        if (keyword != null && !keyword.isBlank()) {

            String word = keyword.strip()
                    .toLowerCase(Locale.ROOT);

            users = users.stream()
                    .filter(user -> (user.getName() != null
                            && user.getName()
                                    .toLowerCase(Locale.ROOT)
                                    .contains(word))
                            ||
                            (user.getEmail() != null
                                    && user.getEmail()
                                            .toLowerCase(Locale.ROOT)
                                            .contains(word)))
                    .toList();
        }

        // 会員ステータスで絞り込み
        if (status != null && !status.isBlank()) {

            users = users.stream()
                    .filter(user -> status.equals(user.getStatus()))
                    .toList();
        }

        return users;
    }
}

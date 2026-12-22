package com.recurrent.projectB.service;

import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.admin.dto.AdminUserListDto;
import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.repository.OrderRepository;
import com.recurrent.projectB.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * 管理者側の会員管理
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminUserService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final UserService userService;

    // ========================================
    // 有効な会員を取得
    // ========================================
    public List<User> findAllUsers() {

        return userRepository.findAll(
                Sort.by(Sort.Direction.DESC, "userId"))
                .stream()
                .filter(user ->
                        User.STATUS_ACTIVE.equals(user.getStatus()))
                .toList();
    }

    // ========================================
    // 有効な会員の総数を取得
    // ========================================
    public long getTotalCount() {

        return findAllUsers().size();
    }

    // ========================================
    // 会員を検索
    // ========================================
    public List<AdminUserListDto> searchUsers(String keyword) {

        List<User> users = findAllUsers();

        // 氏名・メール・電話番号・住所で検索
        if (keyword != null && !keyword.isBlank()) {

            String word = keyword.strip()
                    .toLowerCase(Locale.ROOT);

            users = users.stream()
                    .filter(user ->
                            containsKeyword(user.getName(), word)
                            || containsKeyword(user.getEmail(), word)
                            || containsKeyword(user.getPhoneNumber(), word)
                            || containsKeyword(user.getAddress(), word))
                    .toList();
        }

        // 一覧表示用DTOに変換
        return users.stream()
                .map(this::toListDto)
                .toList();
    }

    // ========================================
    // キーワードの部分一致確認
    // ========================================
    private boolean containsKeyword(String value, String keyword) {

        return value != null
                && value.toLowerCase(Locale.ROOT)
                        .contains(keyword);
    }

    // ========================================
    // EntityからDTOへ変換
    // ========================================
    private AdminUserListDto toListDto(User user) {

        AdminUserListDto dto = new AdminUserListDto();

        dto.setUserId(user.getUserId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setAddress(user.getAddress());
        dto.setVotingTickets(user.getVotingTickets());
        dto.setCreatedAt(user.getCreatedAt());

        // 会員ごとの全注文数を取得
        dto.setOrderCount(
                orderRepository.countByUserUserId(
                        user.getUserId()));

        return dto;
    }

    // ========================================
    // 管理者による会員削除（論理削除）
    // ========================================
    @Transactional
    public String deleteUser(Integer userId) {

        // 削除対象の会員情報を取得
        User user = userService.getActiveUser(userId);

        String name = user.getName();

        // 既存の退会処理を利用
        userService.withdraw(userId);

        // 削除完了メッセージ用に氏名を返す
        return name;
    }
}
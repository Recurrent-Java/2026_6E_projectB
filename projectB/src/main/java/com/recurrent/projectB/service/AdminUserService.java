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

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminUserService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final UserService userService;

    // ========================================
    // 全会員を取得（退会済みを含む）
    // ========================================

    public List<User> findAllUsers() {

        return userRepository.findAll(
                Sort.by(Sort.Direction.DESC, "userId"));
    }

    // ========================================
    // 全会員の総数を取得
    // ========================================

    public long getTotalCount() {

        return userRepository.count();
    }

    // ========================================
    // 会員検索・ステータス絞り込み
    // ========================================

    public List<AdminUserListDto> searchUsers(
            String keyword, String status) {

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

        // 会員ステータスで絞り込み
        if (status != null && !status.isBlank()) {

            users = users.stream()
                    .filter(user ->
                            status.equals(user.getStatus()))
                    .toList();
        }

        return users.stream()
                .map(this::toListDto)
                .toList();
    }

    // ========================================
    // キーワードの部分一致確認
    // ========================================

    private boolean containsKeyword(
            String value, String keyword) {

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
        dto.setStatus(user.getStatus());

        // 全注文数
        dto.setOrderCount(
                orderRepository.countByUserUserId(
                        user.getUserId()));

        // 未発送注文数
        dto.setUnshippedOrderCount(
                orderRepository
                    .countByUserUserIdAndShippingStatusIn(
                        user.getUserId(),
                        List.of("注文受付", "発送準備中")));

        return dto;
    }

    // ========================================
    // 管理者による会員削除（論理削除）
    // ========================================

    @Transactional
    public String deleteUser(Integer userId) {

        User user = userService.getActiveUser(userId);

        String name = user.getName();

        // 既存の退会処理を利用
        userService.withdraw(userId);

        return name;
    }
}
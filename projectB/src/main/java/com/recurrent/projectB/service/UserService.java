
package com.recurrent.projectB.service;

import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.repository.UserRepository;
import com.recurrent.projectB.shop.form.UserEditForm;
import com.recurrent.projectB.shop.form.UserRegisterForm;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OrderService orderService;

    // ========================================
    // 会員登録
    // ========================================
    @Transactional
    public void register(UserRegisterForm form) {

        // メールアドレスの重複確認
        if (userRepository.existsByEmail(form.getEmail())) {
            throw new IllegalArgumentException(
                    "このメールアドレスは既に登録されています");
        }

        // 会員情報を作成
        User user = new User();

        user.setName(form.getName());
        user.setEmail(form.getEmail());

        // 電話番号：未入力の場合はnull
        user.setPhoneNumber(
                form.getPhoneNumber() == null
                        || form.getPhoneNumber().isBlank()
                                ? null
                                : form.getPhoneNumber());

        user.setPostalCode(form.getPostalCode());
        user.setAddress(form.getAddress());

        // パスワードはハッシュ化して保存
        user.setPasswordHash(
                passwordEncoder.encode(form.getPassword()));

        // 初期値
        user.setVotingTickets(0);
        user.setStatus(User.STATUS_ACTIVE);
        user.setWithdrawnAt(null);

        // DBへ保存
        userRepository.save(user);
    }

    // ========================================
    // 会員情報取得
    // ========================================
    public User getActiveUser(Integer userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "会員情報が見つかりません"));

        // 退会済み会員は表示対象外
        if (!User.STATUS_ACTIVE.equals(user.getStatus())) {
            throw new IllegalArgumentException(
                    "有効な会員ではありません");
        }

        return user;
    }

    // ========================================
    // 会員情報更新
    // ========================================
    @Transactional
    public void updateUser(Integer userId, UserEditForm form) {

        // 更新対象の会員情報を取得
        User user = getActiveUser(userId);

        // メールアドレスの重複確認
        userRepository.findByEmail(form.getEmail())
                .ifPresent(existingUser -> {
                    if (!existingUser.getUserId().equals(userId)) {
                        throw new IllegalArgumentException(
                                "このメールアドレスは既に登録されています");
                    }
                });

        // 会員情報を更新
        user.setName(form.getName());
        user.setEmail(form.getEmail());

        // 電話番号：未入力の場合はnull（会員登録と同じ）
        user.setPhoneNumber(
                form.getPhoneNumber() == null
                        || form.getPhoneNumber().isBlank()
                                ? null
                                : form.getPhoneNumber());

        user.setPostalCode(form.getPostalCode());
        user.setAddress(form.getAddress());

        // トランザクション終了時にDBへ反映
        userRepository.save(user);
    }

    // ========================================
    // 会員退会
    // ========================================
    @Transactional
    public void withdraw(Integer userId) {

        // 有効な会員情報を取得
        User user = getActiveUser(userId);

        // 未発送注文がある場合は退会不可
        if (orderService.hasUnshippedOrders(userId)) {
            throw new IllegalStateException(
                    "発送前の注文があるため、現在退会できません。");
        }

        // 退会情報を更新
        user.setStatus(User.STATUS_WITHDRAWN);
        user.setWithdrawnAt(LocalDateTime.now());
        user.setVotingTickets(0);

        userRepository.save(user);
    }
}
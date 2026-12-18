
package com.recurrent.projectB.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.repository.UserRepository;
import com.recurrent.projectB.shop.form.UserRegisterForm;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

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
}

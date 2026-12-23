package com.recurrent.projectB.service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.admin.dto.AdminListDto;
import com.recurrent.projectB.admin.form.AdminDeleteForm;
import com.recurrent.projectB.admin.form.AdminEditForm;
import com.recurrent.projectB.admin.form.AdminRegisterForm;
import com.recurrent.projectB.entity.Admin;
import com.recurrent.projectB.repository.AdminRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    // ========================================
    // 管理者情報の取得
    // ========================================

    public Admin getAdmin(Integer adminId) {

        return adminRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "管理者情報が見つかりません。"));
    }

    // ========================================
    // 管理者一覧の取得
    // ========================================

    public List<AdminListDto> findAllAdmins(
            Integer currentAdminId) {

        return adminRepository
                .findAll(Sort.by(Sort.Direction.ASC, "adminId"))
                .stream()
                .map(admin -> {

                    AdminListDto dto = new AdminListDto();

                    dto.setAdminId(admin.getAdminId());
                    dto.setUsername(admin.getUsername());
                    dto.setCurrentAdmin(
                            Objects.equals(
                                    admin.getAdminId(), currentAdminId));

                    return dto;
                })
                .toList();
    }

    // ========================================
    // 管理者の新規登録
    // ========================================

    @Transactional
    public String register(
            AdminRegisterForm form,
            Integer currentAdminId) {

        // 操作する管理者の本人確認
        verifyCurrentPassword(
                currentAdminId, form.getCurrentPassword());

        String username = validateUsername(form.getUsername());

        // ユーザー名の重複確認
        if (adminRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "このユーザー名は既に使用されています。");
        }

        // パスワードの入力条件確認
        validatePassword(form.getPassword());

        // 確認用パスワードとの一致確認
        if (!Objects.equals(
                form.getPassword(),
                form.getConfirmPassword())) {

            throw new IllegalArgumentException(
                    "パスワードと確認用パスワードが一致しません。");
        }

        // 管理者情報の作成
        Admin admin = new Admin();

        admin.setUsername(username);
        admin.setPasswordHash(
                passwordEncoder.encode(form.getPassword()));

        adminRepository.saveAndFlush(admin);

        return admin.getUsername();
    }

    // ========================================
    // 管理者情報の編集
    // ========================================

    @Transactional
    public String update(
            AdminEditForm form,
            Integer currentAdminId) {

        // 操作する管理者の本人確認
        verifyCurrentPassword(
                currentAdminId, form.getCurrentPassword());

        // 編集対象の管理者を取得
        Admin admin = getAdmin(form.getAdminId());

        String username = validateUsername(form.getUsername());

        // 編集対象自身を除いた重複確認
        if (adminRepository.existsByUsernameAndAdminIdNot(
                username, admin.getAdminId())) {

            throw new IllegalArgumentException(
                    "このユーザー名は既に使用されています。");
        }

        // ユーザー名の変更
        admin.setUsername(username);

        // パスワードが入力されている場合のみ変更
        if (form.getPassword() != null
                && !form.getPassword().isEmpty()) {

            validatePassword(form.getPassword());

            admin.setPasswordHash(
                    passwordEncoder.encode(form.getPassword()));
        }

        adminRepository.saveAndFlush(admin);

        return admin.getUsername();
    }

    // ========================================
    // 管理者の削除
    // ========================================

    @Transactional
    public String delete(
            AdminDeleteForm form,
            Integer currentAdminId) {

        // 自分自身の削除は禁止
        if (Objects.equals(
                form.getAdminId(), currentAdminId)) {

            throw new IllegalArgumentException(
                    "自分自身のアカウントは削除できません。");
        }

        // 操作する管理者の本人確認
        verifyCurrentPassword(
                currentAdminId, form.getCurrentPassword());

        // 削除対象の管理者を取得
        Admin admin = getAdmin(form.getAdminId());

        String username = admin.getUsername();

        // 管理者の物理削除
        adminRepository.delete(admin);
        adminRepository.flush();

        return username;
    }

    // ========================================
    // 本人確認
    // ========================================

    private void verifyCurrentPassword(
            Integer currentAdminId,
            String currentPassword) {

        Admin currentAdmin = getAdmin(currentAdminId);

        if (currentPassword == null
                || currentPassword.getBytes(
                        StandardCharsets.UTF_8).length > 72
                || !passwordEncoder.matches(
                        currentPassword,
                        currentAdmin.getPasswordHash())) {

            throw new IllegalArgumentException(
                    "あなたのパスワードが正しくありません。");
        }
    }

    // ========================================
    // ユーザー名の入力条件確認
    // ========================================

    private String validateUsername(String username) {

        if (username == null || username.isBlank()) {

            throw new IllegalArgumentException(
                    "ユーザー名を入力してください。");
        }

        // 半角英数字・アンダーバー3〜20文字
        if (!username.matches("^[a-zA-Z0-9_]{3,20}$")) {

            throw new IllegalArgumentException(
                    "ユーザー名は半角英数字・アンダーバー3〜20文字で入力してください。");
        }

        return username;
    }

    // ========================================
    // パスワードの入力条件確認
    // ========================================

    private void validatePassword(String password) {

        // 英大文字・英小文字・数字を含む8文字以上
        if (password == null
                || !password.matches(
                        "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9]).{8,}$")) {

            throw new IllegalArgumentException(
                    "パスワードは8文字以上で、英大文字・英小文字・数字を含めてください。");
        }

        // BCryptの入力上限を確認
        if (password.getBytes(
                StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "パスワードは72バイト以内で入力してください。");
        }
    }
}
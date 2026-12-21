package com.recurrent.projectB.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.admin.dto.InquiryDetailDto;
import com.recurrent.projectB.admin.dto.InquiryListDto;
import com.recurrent.projectB.admin.dto.InquiryMemoDto;
import com.recurrent.projectB.admin.form.InquiryMemoForm;
import com.recurrent.projectB.admin.form.InquiryStatusForm;
import com.recurrent.projectB.entity.Admin;
import com.recurrent.projectB.entity.Inquiry;
import com.recurrent.projectB.entity.InquiryMemo;
import com.recurrent.projectB.entity.Order;
import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.repository.AdminRepository;
import com.recurrent.projectB.repository.InquiryMemoRepository;
import com.recurrent.projectB.repository.InquiryRepository;
import com.recurrent.projectB.repository.OrderRepository;
import com.recurrent.projectB.repository.UserRepository;
import com.recurrent.projectB.shop.form.InquiryForm;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InquiryService {

    private final InquiryRepository inquiryRepository;
    private final InquiryMemoRepository inquiryMemoRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final AdminRepository adminRepository;

    // ========================================
    // 会員側：会員情報取得
    // ========================================
    public User getActiveUser(Integer userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("会員情報が見つかりません"));

        // 退会済み会員からの問い合わせを防止
        if (!User.STATUS_ACTIVE.equals(user.getStatus())) {
            throw new IllegalArgumentException("有効な会員ではありません");
        }

        return user;
    }

    // ========================================
    // 会員側：本人の注文履歴取得
    // ========================================
    public List<Order> getUserOrders(Integer userId) {

        getActiveUser(userId);

        return orderRepository
                .findByUserUserIdOrderByOrderedAtDesc(userId);
    }

    // ========================================
    // 会員側：お問い合わせ登録
    // ========================================
    @Transactional
    public Integer registerInquiry(
            Integer userId, InquiryForm form) {

        // ログイン済み会員の情報を取得
        User user = getActiveUser(userId);

        // 注文IDが指定されている場合は本人の注文か確認
        if (form.getOrderId() != null) {

            orderRepository
                    .findByOrderIdAndUserUserId(
                            form.getOrderId(), userId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "対象の注文情報が見つかりません"));
        }

        Inquiry inquiry = new Inquiry();

        // 会員情報はサーバー側で取得・設定
        inquiry.setUserId(user.getUserId());
        inquiry.setName(user.getName());
        inquiry.setEmail(user.getEmail());

        // 電話番号は任意入力
        // 未入力の場合はnullとして保存
        inquiry.setTel(
                form.getTel() == null || form.getTel().isBlank()
                        ? null
                        : form.getTel());

        // お問い合わせ内容を設定
        inquiry.setType(form.getType());
        inquiry.setOrderId(form.getOrderId());
        inquiry.setContent(form.getContent());

        // 初期ステータス
        inquiry.setStatus(Inquiry.STATUS_UNHANDLED);

        // 最終更新日時
        inquiry.setUpdatedAt(LocalDateTime.now());

        // 受付時点では対応管理者なし
        inquiry.setAdminId(null);

        // DBへ保存
        Inquiry savedInquiry = inquiryRepository.save(inquiry);

        return savedInquiry.getInquiryId();
    }

    // ========================================
    // 会員側：お問い合わせ受付日時取得
    // ========================================
    public LocalDateTime getInquiryDate(
            Integer inquiryId, Integer userId) {

        return inquiryRepository.findInquiredAt(inquiryId, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "お問い合わせ情報が見つかりません"));
    }

    // ========================================
    // 管理者側：お問い合わせ一覧取得
    // ========================================
    public List<InquiryListDto> getInquiryList() {

        return inquiryRepository
                .findAllByOrderByInquiredAtDesc()
                .stream()
                .map(this::toListDto)
                .toList();
    }

    // ========================================
    // 管理者側：お問い合わせ全件数取得
    // ========================================
    public long getTotalCount() {

        return inquiryRepository.count();
    }

    // ========================================
    // 管理者側：ステータス別件数取得
    // ========================================
    public long getStatusCount(String status) {

        return inquiryRepository.countByStatus(status);
    }

    // ========================================
    // 管理者側：お問い合わせ検索・絞り込み
    // ========================================
    public List<InquiryListDto> searchInquiries(
            String keyword, String status, String type) {

        // 受付日時の降順で取得
        return inquiryRepository
                .findAllByOrderByInquiredAtDesc()
                .stream()

                // ステータスによる絞り込み
                .filter(inquiry -> status == null
                        || status.isBlank()
                        || status.equals(inquiry.getStatus()))

                // お問い合わせ種別による絞り込み
                .filter(inquiry -> type == null
                        || type.isBlank()
                        || type.equals(inquiry.getType()))

                // キーワード検索
                .filter(inquiry -> matchesKeyword(inquiry, keyword))

                // DTOへ変換
                .map(this::toListDto)
                .toList();
    }

    // ========================================
    // キーワード検索の判定
    // ========================================
    private boolean matchesKeyword(
            Inquiry inquiry, String keyword) {

        // キーワード未入力の場合は全件対象
        if (keyword == null || keyword.isBlank()) {
            return true;
        }

        String searchWord = keyword.strip();

        return containsIgnoreCase(
                formatInquiryNumber(inquiry.getInquiryId()),
                searchWord)
                || containsIgnoreCase(
                        inquiry.getName(), searchWord)
                || containsIgnoreCase(
                        inquiry.getEmail(), searchWord)
                || containsIgnoreCase(
                        inquiry.getContent(), searchWord);
    }

    // ========================================
    // 大文字・小文字を区別しない部分一致検索
    // ========================================
    private boolean containsIgnoreCase(
            String value, String keyword) {

        return value != null
                && value.toLowerCase(java.util.Locale.ROOT)
                        .contains(keyword.toLowerCase(
                                java.util.Locale.ROOT));
    }

    // ========================================
    // 管理者側：お問い合わせ詳細取得
    // ========================================
    public InquiryDetailDto getInquiryDetail(
            Integer inquiryId) {

        Inquiry inquiry = findInquiry(inquiryId);

        return toDetailDto(inquiry);
    }

    // ========================================
    // 管理者側：ステータス変更
    // ========================================
    @Transactional
    public void updateStatus(
            Integer inquiryId,
            Integer adminId,
            InquiryStatusForm form) {

        // お問い合わせ情報取得
        Inquiry inquiry = findInquiry(inquiryId);

        // 操作管理者情報取得
        Admin admin = findAdmin(adminId);

        String oldStatus = inquiry.getStatus();
        String newStatus = form.getStatus();

        // 不正なステータスを防止
        if (!Inquiry.STATUS_UNHANDLED.equals(newStatus)
                && !Inquiry.STATUS_IN_PROGRESS.equals(newStatus)
                && !Inquiry.STATUS_COMPLETED.equals(newStatus)) {

            throw new IllegalArgumentException(
                    "正しい対応ステータスを選択してください");
        }

        // ステータスが変更されていなければ処理しない
        if (Objects.equals(oldStatus, newStatus)) {
            return;
        }

        // ステータス更新
        inquiry.setStatus(newStatus);

        // 最終対応管理者を更新
        inquiry.setAdminId(admin.getAdminId());

        // 最終更新日時を更新
        inquiry.setUpdatedAt(LocalDateTime.now());

        inquiryRepository.save(inquiry);

        // ステータス変更履歴を自動登録
        String memoContent = "ステータスを「" + oldStatus
                + "」から「" + newStatus
                + "」に変更しました。";

        saveMemo(inquiry, admin, memoContent, true);
    }

    // ========================================
    // 管理者側：手動対応メモ登録
    // ========================================
    @Transactional
    public void addMemo(
            Integer inquiryId,
            Integer adminId,
            InquiryMemoForm form) {

        Inquiry inquiry = findInquiry(inquiryId);
        Admin admin = findAdmin(adminId);

        // 空欄・空白のみのメモを防止
        if (form.getContent() == null
                || form.getContent().isBlank()) {

            throw new IllegalArgumentException(
                    "対応メモを入力してください");
        }

        // 手動対応メモを登録
        saveMemo(inquiry, admin, form.getContent(), false);

        // 最終対応管理者を更新
        inquiry.setAdminId(admin.getAdminId());

        // 最終更新日時を更新
        inquiry.setUpdatedAt(LocalDateTime.now());

        // 対応ステータスは変更しない
        inquiryRepository.save(inquiry);
    }

    // ========================================
    // 共通処理：対応メモ保存
    // ========================================
    private void saveMemo(
            Inquiry inquiry,
            Admin admin,
            String content,
            boolean isSystem) {

        InquiryMemo memo = new InquiryMemo();

        memo.setInquiryId(inquiry.getInquiryId());
        memo.setAdminId(admin.getAdminId());

        // 登録時点の管理者ユーザー名を保存
        memo.setAdminUsername(admin.getUsername());

        memo.setContent(content);

        // 自動記録・手動記録を区別
        memo.setIsSystem(isSystem);

        inquiryMemoRepository.save(memo);
    }

    // ========================================
    // 共通処理：お問い合わせ情報取得
    // ========================================
    private Inquiry findInquiry(Integer inquiryId) {

        return inquiryRepository.findById(inquiryId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "お問い合わせ情報が見つかりません"));
    }

    // ========================================
    // 共通処理：管理者情報取得
    // ========================================
    private Admin findAdmin(Integer adminId) {

        return adminRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "管理者情報が見つかりません"));
    }

    // ========================================
    // 共通処理：表示用お問い合わせ番号生成
    // ========================================
    private String formatInquiryNumber(Integer inquiryId) {

        // 例：1 → Q00000001
        return String.format(
                java.util.Locale.ROOT, "Q%08d", inquiryId);
    }

    // ========================================
    // Entity → 一覧DTO変換
    // ========================================
    private InquiryListDto toListDto(Inquiry inquiry) {

        InquiryListDto dto = new InquiryListDto();

        dto.setInquiryId(inquiry.getInquiryId());
        dto.setInquiryNumber(
                formatInquiryNumber(inquiry.getInquiryId()));

        dto.setInquiredAt(inquiry.getInquiredAt());
        dto.setName(inquiry.getName());
        dto.setEmail(inquiry.getEmail());
        dto.setType(inquiry.getType());
        dto.setContent(inquiry.getContent());
        dto.setOrderId(inquiry.getOrderId());
        dto.setStatus(inquiry.getStatus());
        dto.setUpdatedAt(inquiry.getUpdatedAt());

        return dto;
    }

    //========================================
    //Entity → 詳細DTO変換
    //========================================
    private InquiryDetailDto toDetailDto(Inquiry inquiry) {

        InquiryDetailDto dto = new InquiryDetailDto();

        dto.setInquiryId(inquiry.getInquiryId());
        dto.setInquiryNumber(
                formatInquiryNumber(inquiry.getInquiryId()));

        dto.setUserId(inquiry.getUserId());

        // 現在の投票券枚数を取得
        User user = userRepository.findById(inquiry.getUserId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "会員情報が見つかりません"));

        dto.setVotingTickets(user.getVotingTickets());

        dto.setInquiredAt(inquiry.getInquiredAt());
        dto.setName(inquiry.getName());
        dto.setEmail(inquiry.getEmail());
        dto.setTel(inquiry.getTel());
        dto.setType(inquiry.getType());
        dto.setOrderId(inquiry.getOrderId());
        dto.setContent(inquiry.getContent());
        dto.setStatus(inquiry.getStatus());
        dto.setUpdatedAt(inquiry.getUpdatedAt());
        dto.setAdminId(inquiry.getAdminId());

        // 対応メモを登録日時の昇順で取得
        List<InquiryMemoDto> memos = inquiryMemoRepository
                .findByInquiryIdOrderByCreatedAtAsc(
                        inquiry.getInquiryId())
                .stream()
                .map(this::toMemoDto)
                .toList();

        dto.setMemos(memos);

        return dto;
    }

    // ========================================
    // Entity → 対応メモDTO変換
    // ========================================
    private InquiryMemoDto toMemoDto(InquiryMemo memo) {

        InquiryMemoDto dto = new InquiryMemoDto();

        dto.setMemoId(memo.getMemoId());
        dto.setAdminId(memo.getAdminId());
        dto.setAdminUsername(memo.getAdminUsername());
        dto.setContent(memo.getContent());
        dto.setCreatedAt(memo.getCreatedAt());
        dto.setIsSystem(memo.getIsSystem());

        return dto;
    }
}
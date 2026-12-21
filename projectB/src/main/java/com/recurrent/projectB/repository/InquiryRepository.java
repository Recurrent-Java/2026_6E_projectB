package com.recurrent.projectB.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.recurrent.projectB.entity.Inquiry;

@Repository
public interface InquiryRepository extends JpaRepository<Inquiry, Integer> {

    // お問い合わせ一覧（新着順）
    List<Inquiry> findAllByOrderByInquiredAtDesc();

    // ステータス別のお問い合わせ一覧
    List<Inquiry> findByStatusOrderByInquiredAtDesc(String status);

    // お問い合わせ種別による検索
    List<Inquiry> findByTypeOrderByInquiredAtDesc(String type);

    // 会員IDによるお問い合わせ取得
    List<Inquiry> findByUserIdOrderByInquiredAtDesc(Integer userId);

    // お問い合わせIDと会員IDから受付日時を取得
    @Query("SELECT i.inquiredAt FROM Inquiry i "
            + "WHERE i.inquiryId = :inquiryId "
            + "AND i.userId = :userId")
    Optional<LocalDateTime> findInquiredAt(
            @Param("inquiryId") Integer inquiryId,
            @Param("userId") Integer userId);

    // ステータス別のお問い合わせ件数取得
    long countByStatus(String status);
}
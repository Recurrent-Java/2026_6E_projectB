package com.recurrent.projectB.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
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
}
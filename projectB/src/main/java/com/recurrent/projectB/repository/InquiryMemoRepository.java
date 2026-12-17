package com.recurrent.projectB.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.recurrent.projectB.entity.InquiryMemo;

@Repository
public interface InquiryMemoRepository extends JpaRepository<InquiryMemo, Integer> {

    // お問い合わせIDに紐づく対応履歴を取得（古い順）
    List<InquiryMemo> findByInquiryIdOrderByCreatedAtAsc(Integer inquiryId);
}
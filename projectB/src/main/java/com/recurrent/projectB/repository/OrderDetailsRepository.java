package com.recurrent.projectB.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectB.entity.OrderDetails;

public interface OrderDetailsRepository
        extends JpaRepository<OrderDetails, Integer> {

    // 注文IDから注文明細一覧を取得
    List<OrderDetails> findByOrderOrderId(Integer orderId);
}

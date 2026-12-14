package com.recurrent.projectB.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectB.entity.Orders;

public interface OrdersRepository extends JpaRepository<Orders, Integer> {

    // 会員の注文履歴を注文日時の降順で取得
    List<Orders> findByUserUserIdOrderByOrderedAtDesc(
            Integer userId);

    // 注文IDと会員IDから注文情報を取得
    Optional<Orders> findByOrderIdAndUserUserId(
            Integer orderId, Integer userId);

    // 未発送注文の存在確認
    boolean existsByUserUserIdAndShippingStatusIn(
            Integer userId, List<String> shippingStatuses);
}
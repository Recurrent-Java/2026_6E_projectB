package com.recurrent.projectB.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.recurrent.projectB.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    // 会員の注文履歴を注文日時の降順で取得
    List<Order> findByUserUserIdOrderByOrderedAtDesc(
            Integer userId);

    // 会員ごとの全注文数を取得（キャンセル済みを含む）
    long countByUserUserId(Integer userId);

    // 会員ごとの未発送注文数を取得
    long countByUserUserIdAndShippingStatusIn(
            Integer userId,
            List<String> shippingStatuses);

    // 注文IDと会員IDから注文情報を取得
    Optional<Order> findByOrderIdAndUserUserId(
            Integer orderId, Integer userId);

    // 未発送注文の存在確認
    boolean existsByUserUserIdAndShippingStatusIn(
            Integer userId, List<String> shippingStatuses);

    // 会員による注文キャンセル
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Order o
            SET o.shippingStatus = 'キャンセル',
                o.cancelledAt = :cancelledAt
            WHERE o.orderId = :orderId
              AND o.user.userId = :userId
              AND o.shippingStatus IN ('注文受付', '発送準備中')
              AND o.cancelledAt IS NULL
              AND o.shippedAt IS NULL
            """)
    int cancelOrderByUser(
            @Param("orderId") Integer orderId,
            @Param("userId") Integer userId,
            @Param("cancelledAt") LocalDateTime cancelledAt);

    // 管理者による注文キャンセル
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Order o
            SET o.shippingStatus = 'キャンセル',
                o.cancelledAt = :cancelledAt
            WHERE o.orderId = :orderId
              AND o.shippingStatus IN ('注文受付', '発送準備中')
              AND o.cancelledAt IS NULL
              AND o.shippedAt IS NULL
            """)
    int cancelOrderByAdmin(
            @Param("orderId") Integer orderId,
            @Param("cancelledAt") LocalDateTime cancelledAt);

    // 注文受付から発送準備中へ変更
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Order o
            SET o.shippingStatus = '発送準備中'
            WHERE o.orderId = :orderId
              AND o.shippingStatus = '注文受付'
              AND o.cancelledAt IS NULL
              AND o.shippedAt IS NULL
            """)
    int prepareOrder(
            @Param("orderId") Integer orderId);

    // 発送準備中から発送済みへ変更
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Order o
            SET o.shippingStatus = '発送済み',
                o.shippedAt = :shippedAt
            WHERE o.orderId = :orderId
              AND o.shippingStatus = '発送準備中'
              AND o.cancelledAt IS NULL
              AND o.shippedAt IS NULL
            """)
    int shipOrder(
            @Param("orderId") Integer orderId,
            @Param("shippedAt") LocalDateTime shippedAt);

}
package com.recurrent.projectB.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectB.entity.OrderDetail;

public interface OrderDetailRepository
        extends JpaRepository<OrderDetail, Integer> {

    // 注文IDから注文明細一覧を取得
    List<OrderDetail> findByOrderOrderId(Integer orderId);

    // 会員IDから注文明細一覧を一括取得
    @EntityGraph(attributePaths = { "order" })
    List<OrderDetail> findByOrderUserUserIdOrderByOrderDetailIdAsc(
            Integer userId);

}
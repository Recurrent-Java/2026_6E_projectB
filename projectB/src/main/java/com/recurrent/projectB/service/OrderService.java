package com.recurrent.projectB.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.repository.OrderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository ordersRepository;

    // 未発送注文の存在確認
    public boolean hasUnshippedOrders(Integer userId) {

        return ordersRepository
                .existsByUserUserIdAndShippingStatusIn(
                        userId,
                        List.of("注文受付", "発送準備中"));
    }
}

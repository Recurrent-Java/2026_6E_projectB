
package com.recurrent.projectB.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.entity.Inquiry;
import com.recurrent.projectB.repository.InquiryRepository;
import com.recurrent.projectB.repository.OrderRepository;
import com.recurrent.projectB.repository.ProductRepository;
import com.recurrent.projectB.repository.UserRepository;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final InquiryRepository inquiryRepository;

    /**
     * 管理画面の各件数を取得
     */
    @Transactional(readOnly = true)
    public DashboardData getDashboardData() {

        DashboardData data = new DashboardData();

        data.setUserCount(userRepository.count());
        data.setProductCount(productRepository.count());
        data.setOrderCount(orderRepository.count());

        data.setInquiryCount(
                inquiryRepository.countByStatus(
                        Inquiry.STATUS_UNHANDLED));

        return data;
    }

    /**
     * ダッシュボード表示用データ
     */
    @Getter
    @lombok.Setter
    public static class DashboardData {

        private long userCount;
        private long productCount;
        private long orderCount;
        private long inquiryCount;
    }
}

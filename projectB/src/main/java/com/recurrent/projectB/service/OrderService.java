package com.recurrent.projectB.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.entity.Cart;
import com.recurrent.projectB.entity.Order;
import com.recurrent.projectB.entity.OrderDetail;
import com.recurrent.projectB.entity.Product;
import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.repository.CartRepository;
import com.recurrent.projectB.repository.OrderDetailRepository;
import com.recurrent.projectB.repository.OrderRepository;
import com.recurrent.projectB.repository.UserRepository;
import com.recurrent.projectB.shop.form.OrderForm;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository ordersRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final OrderDetailRepository orderDetailRepository;

    // 会員情報を取得
    public User getMemberInfo(Integer userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "会員情報が見つかりません。"));

        // 会員ステータスを確認
        if (!User.STATUS_ACTIVE.equals(user.getStatus())) {
            throw new IllegalStateException(
                    "現在、このアカウントは利用できません。");
        }

        return user;
    }

    // 未発送注文の存在確認
    public boolean hasUnshippedOrders(Integer userId) {

        return ordersRepository.existsByUserUserIdAndShippingStatusIn(
                userId, List.of("注文受付", "発送準備中"));
    }

    // 注文確認画面の配送先初期値を設定する
    public OrderForm getOrderForm(Integer userId) {

        // 会員情報を取得
        User user = getMemberInfo(userId);

        // 配送先情報を設定
        OrderForm form = new OrderForm();

        form.setShippingName(user.getName());
        form.setShippingPhoneNumber(user.getPhoneNumber());
        form.setShippingPostalCode(user.getPostalCode());
        form.setShippingAddress(user.getAddress());

        return form;
    }

    // 注文確定処理
    @Transactional
    public Integer createOrder(Integer userId, OrderForm form) {

        // 会員情報を排他ロック付きで取得
        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "会員情報が見つかりません。"));

        // 会員ステータスを確認
        if (!User.STATUS_ACTIVE.equals(user.getStatus())) {
            throw new IllegalStateException(
                    "現在、このアカウントは利用できません。");
        }

        // 排他ロック取得後にカート情報を取得
        List<Cart> cartList = cartRepository.findByUserUserId(userId);

        // カートが空の場合は注文不可
        if (cartList.isEmpty()) {
            throw new IllegalStateException(
                    "カートに商品が入っていません。");
        }

        // 合計金額を初期化
        long totalAmount = 0;

        // 商品の販売状況を確認し、合計金額を計算
        for (Cart cart : cartList) {

            Product product = cart.getProduct();

            // 販売中の商品か確認
            if (!"販売中".equals(product.getSalesStatus())) {
                throw new IllegalStateException(
                        product.getName() + "は現在購入できません。");
            }

            // 数量を確認
            if (cart.getQuantity() == null || cart.getQuantity() <= 0) {
                throw new IllegalStateException(
                        "商品の数量が正しくありません。");
            }

            // 商品価格を確認
            if (product.getPrice() == null || product.getPrice() < 0) {
                throw new IllegalStateException(
                        "商品の価格が正しくありません。");
            }

            // 商品ごとの小計を合算
            totalAmount += (long) product.getPrice() * cart.getQuantity();

            // 合計金額の上限を確認
            if (totalAmount > Integer.MAX_VALUE) {
                throw new IllegalStateException(
                        "注文金額が上限を超えています。");
            }
        }

        // 注文情報を作成
        Order order = new Order();

        order.setUser(user);
        order.setShippingStatus("注文受付");
        order.setTotalAmount((int) totalAmount);
        order.setShippingName(form.getShippingName());
        order.setShippingPhoneNumber(form.getShippingPhoneNumber());
        order.setShippingPostalCode(form.getShippingPostalCode());
        order.setShippingAddress(form.getShippingAddress());
        order.setPaymentMethod(form.getPaymentMethod());

        // 注文情報を登録
        Order savedOrder = ordersRepository.save(order);

        // 注文明細を登録
        for (Cart cart : cartList) {

            Product product = cart.getProduct();

            OrderDetail orderDetail = new OrderDetail();

            orderDetail.setOrder(savedOrder);
            orderDetail.setProduct(product);
            orderDetail.setQuantity(cart.getQuantity());
            orderDetail.setUnitPrice(product.getPrice());
            orderDetail.setProductName(product.getName());

            orderDetailRepository.save(orderDetail);
        }

        // 注文した商品をカートから削除
        cartRepository.deleteAll(cartList);

        // 登録した注文IDを返す
        return savedOrder.getOrderId();
    }

    // 注文情報を取得
    public Order getOrder(Integer userId, Integer orderId) {

        return ordersRepository.findByOrderIdAndUserUserId(orderId, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "注文情報が見つかりません。"));
    }

    // 注文明細一覧を取得
    public List<OrderDetail> getOrderDetails(
            Integer userId, Integer orderId) {

        // 本人の注文であることを確認
        getOrder(userId, orderId);

        return orderDetailRepository.findByOrderOrderId(orderId);
    }

    // 獲得予定投票券の枚数を計算
    public long getEarnedTickets(List<OrderDetail> orderDetails) {

        return orderDetails.stream()
                .mapToLong(OrderDetail::getQuantity)
                .sum();
    }

    // 現在の保有投票券枚数を取得
    public Integer getVotingTickets(Integer userId) {

        User user = getMemberInfo(userId);

        return user.getVotingTickets();
    }

    // 会員の注文履歴を取得
    public List<Order> getOrderHistory(Integer userId) {

        return ordersRepository
                .findByUserUserIdOrderByOrderedAtDesc(userId);
    }

    // 会員の注文明細を注文IDごとに分類
    public Map<Integer, List<OrderDetail>> getOrderDetailsMap(
            Integer userId) {

        // 会員の注文明細を一括取得
        List<OrderDetail> orderDetails = orderDetailRepository
                .findByOrderUserUserIdOrderByOrderDetailIdAsc(userId);

        // 注文IDをキーとして注文明細を分類
        return orderDetails.stream()
                .collect(Collectors.groupingBy(
                        detail -> detail.getOrder().getOrderId()));
    }

    // 会員による注文キャンセル
    @Transactional
    public void cancelOrder(Integer userId, Integer orderId) {

        // 会員情報を取得
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "会員情報が見つかりません。"));

        // 会員ステータスを確認
        if (!User.STATUS_ACTIVE.equals(user.getStatus())) {
            throw new IllegalStateException(
                    "現在、このアカウントは利用できません。");
        }

        // 条件付きUPDATEで注文をキャンセル
        int updatedCount = ordersRepository.cancelOrderByUser(
                orderId, userId, LocalDateTime.now());

        // 更新件数からキャンセルの成否を判定
        if (updatedCount != 1) {
            throw new IllegalStateException(
                    "この注文はキャンセルできません。");
        }
    }
}
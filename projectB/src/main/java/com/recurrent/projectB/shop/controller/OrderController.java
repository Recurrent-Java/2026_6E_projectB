package com.recurrent.projectB.shop.controller;

import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.common.util.CurrentUser;
import com.recurrent.projectB.entity.Cart;
import com.recurrent.projectB.entity.Order;
import com.recurrent.projectB.entity.OrderDetail;
import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.service.CartService;
import com.recurrent.projectB.service.OrderService;
import com.recurrent.projectB.shop.form.OrderForm;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class OrderController {

    private final CartService cartService;
    private final OrderService orderService;

    // 注文内容の確認画面を表示する
    @GetMapping("/order/confirm")
    public String showConfirm(
            Model model,
            RedirectAttributes redirectAttributes) {

        // ログイン中の会員IDを取得
        Integer userId = getCurrentUserId();

        // カート一覧を取得
        List<Cart> cartList = cartService.getCartList(userId);

        // カートが空の場合はカート画面に戻る
        if (cartList.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "カートに商品が入っていません。");

            return "redirect:/cart";
        }

        // 配送先の初期値を取得
        OrderForm orderForm = orderService.getOrderForm(userId);

        // 画面にデータを渡す
        setConfirmModel(model, cartList);
        model.addAttribute("orderForm", orderForm);

        return "shop/order/confirm";
    }

    // 注文確定処理
    @PostMapping("/order/complete")
    public String completeOrder(
            @Valid @ModelAttribute("orderForm") OrderForm orderForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        // ログイン中の会員IDを取得
        Integer userId = getCurrentUserId();

        // 入力チェック
        if (bindingResult.hasErrors()) {

            // 注文確認画面の再表示に必要なカート情報を取得
            List<Cart> cartList = cartService.getCartList(userId);

            // カートが空の場合はカート画面に戻る
            if (cartList.isEmpty()) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "カートに商品が入っていません。");

                return "redirect:/cart";
            }

            // 注文確認画面の情報を設定
            setConfirmModel(model, cartList);

            return "shop/order/confirm";
        }

        try {

            // 注文確定処理
            // Service内で排他ロック取得後にカート情報を取得
            Integer orderId = orderService.createOrder(
                    userId, orderForm);

            // 注文完了画面へリダイレクト
            redirectAttributes.addAttribute("orderId", orderId);

            return "redirect:/order/complete/{orderId}";

        } catch (IllegalArgumentException | IllegalStateException e) {

            // 注文確定失敗後のカート情報を取得
            List<Cart> cartList = cartService.getCartList(userId);

            // カートが空の場合はカート画面に戻る
            if (cartList.isEmpty()) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", e.getMessage());

                return "redirect:/cart";
            }

            // エラーメッセージを設定
            model.addAttribute("errorMessage", e.getMessage());

            // 注文確認画面の情報を再設定
            setConfirmModel(model, cartList);

            return "shop/order/confirm";
        }
    }

    // 注文完了画面を表示する
    @GetMapping("/order/complete/{orderId}")
    public String showComplete(
            @PathVariable("orderId") Integer orderId,
            Model model,
            RedirectAttributes redirectAttributes) {

        // ログイン中の会員IDを取得
        Integer userId = getCurrentUserId();

        try {

            // 本人の注文情報を取得
            Order order = orderService.getOrder(userId, orderId);

            // 注文明細一覧を取得
            List<OrderDetail> orderDetails = orderService.getOrderDetails(userId, orderId);

            // 注文に対応する投票券枚数を取得
            long earnedTickets = orderService.getEarnedTickets(orderDetails);

            // 現在の保有投票券枚数を取得
            Integer votingTickets = orderService.getVotingTickets(userId);

            // 画面にデータを渡す
            model.addAttribute("order", order);
            model.addAttribute("orderDetails", orderDetails);
            model.addAttribute("earnedTickets", earnedTickets);
            model.addAttribute("votingTickets", votingTickets);

            return "shop/order/complete";

        } catch (IllegalArgumentException e) {

            // 注文情報を取得できない場合
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());

            return "redirect:/cart";
        }
    }

    // 注文履歴一覧を表示する
    @GetMapping("/mypage/order")
    public String showHistory(Model model) {

        // ログイン中の会員IDを取得
        Integer userId = getCurrentUserId();

        // マイページ共通サイドバーの表示情報を設定
        setMypageModel(model, userId);

        // 会員本人の注文履歴を取得
        List<Order> orderList = orderService.getOrderHistory(userId);

        // 注文明細を注文IDごとに取得
        Map<Integer, List<OrderDetail>> orderDetailsMap = orderService.getOrderDetailsMap(userId);

        // 画面にデータを渡す
        model.addAttribute("orderList", orderList);
        model.addAttribute("orderDetailsMap", orderDetailsMap);

        return "shop/mypage/order-list";
    }

    // 注文詳細画面を表示する
    @GetMapping("/mypage/order/{orderId}")
    public String showDetail(
            @PathVariable("orderId") Integer orderId,
            Model model,
            RedirectAttributes redirectAttributes) {

        // ログイン中の会員IDを取得
        Integer userId = getCurrentUserId();

        try {

            // マイページ共通サイドバーの表示情報を設定
            setMypageModel(model, userId);

            // 本人の注文情報を取得
            Order order = orderService.getOrder(userId, orderId);

            // 注文明細一覧を取得
            List<OrderDetail> orderDetails = orderService.getOrderDetails(userId, orderId);

            // 注文に対応する投票券枚数を取得
            long earnedTickets = orderService.getEarnedTickets(orderDetails);

            // キャンセル可能か判定
            boolean cancellable = order.getCancelledAt() == null
                    && ("注文受付".equals(order.getShippingStatus())
                            || "発送準備中".equals(order.getShippingStatus()));

            // 画面にデータを渡す
            model.addAttribute("order", order);
            model.addAttribute("orderDetails", orderDetails);
            model.addAttribute("earnedTickets", earnedTickets);
            model.addAttribute("cancellable", cancellable);

            return "shop/mypage/order-detail";

        } catch (IllegalArgumentException e) {

            // 注文情報を取得できない場合
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());

            return "redirect:/mypage/order";
        }
    }

    // 会員による注文キャンセル
    @PostMapping("/mypage/order/cancel")
    public String cancelOrder(
            @RequestParam("orderId") Integer orderId,
            RedirectAttributes redirectAttributes) {

        // ログイン中の会員IDを取得
        Integer userId = getCurrentUserId();

        try {

            // 注文キャンセル処理
            orderService.cancelOrder(userId, orderId);

            // 成功メッセージを設定
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "注文" + orderId + "をキャンセルしました");

        } catch (IllegalArgumentException | IllegalStateException e) {

            // エラーメッセージを設定
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        // 注文履歴画面へリダイレクト
        return "redirect:/mypage/order";
    }

    // 注文確認画面の表示情報を設定
    private void setConfirmModel(
            Model model, List<Cart> cartList) {

        // 商品点数と合計金額を計算
        long totalQuantity = cartService.getTotalQuantity(cartList);

        long totalPrice = cartService.getTotalPrice(cartList);

        // 画面にデータを渡す
        model.addAttribute("cartList", cartList);
        model.addAttribute("totalQuantity", totalQuantity);
        model.addAttribute("totalPrice", totalPrice);

        // 獲得予定投票券（商品1個につき1枚）
        model.addAttribute("earnedTickets", totalQuantity);
    }

    // マイページ共通サイドバーの表示情報を設定
    private void setMypageModel(Model model, Integer userId) {

        // 会員情報を取得
        User user = orderService.getMemberInfo(userId);

        // サイドバー用の会員情報を設定
        model.addAttribute("memberName", user.getName());
        model.addAttribute("votingTickets", user.getVotingTickets());
    }

    // ログイン中の会員IDを取得
    private Integer getCurrentUserId() {

        return CurrentUser.get()
                .filter(user -> user.getRole() == LoginUserDetails.Role.MEMBER)
                .map(LoginUserDetails::getId)
                .orElseThrow(() -> new AccessDeniedException(
                        "会員ログインが必要です。"));
    }
}
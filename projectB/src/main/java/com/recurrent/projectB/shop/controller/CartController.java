package com.recurrent.projectB.shop.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectB.common.security.LoginUserDetails;
import com.recurrent.projectB.common.util.CurrentUser;
import com.recurrent.projectB.entity.Cart;
import com.recurrent.projectB.service.CartService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // カート追加
    @PostMapping("/add")
    public String addCart(
            @RequestParam Integer productId,
            @RequestParam Integer quantity,
            RedirectAttributes redirectAttributes) {

        Integer userId = getCurrentUserId();

        try {
            cartService.addCart(userId, productId, quantity);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "カートに追加しました。");

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/cart";
    }

    // 非同期通信によるカート追加
    @PostMapping("/add/ajax")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addCartAjax(
            @RequestParam Integer productId,
            @RequestParam Integer quantity) {

        Integer userId = getCurrentUserId();

        try {
            cartService.addCart(userId, productId, quantity);

        } catch (IllegalArgumentException | IllegalStateException e) {

            return createErrorResponse(e.getMessage());

        } catch (ArithmeticException e) {

            return createErrorResponse(
                    "これ以上商品を追加できません。");
        }

        return createCartResponse(
                userId,
                "カートに追加しました（" + quantity + "点）");
    }

    // カート一覧画面を表示する
    @GetMapping
    public String showCart(Model model) {

        Integer userId = getCurrentUserId();

        // カート一覧を取得
        List<Cart> cartList = cartService.getCartList(userId);

        // 商品点数と合計金額を計算
        long totalQuantity = cartService.getTotalQuantity(cartList);
        long totalPrice = cartService.getTotalPrice(cartList);

        // 画面にデータを渡す
        model.addAttribute("cartList", cartList);
        model.addAttribute("totalQuantity", totalQuantity);
        model.addAttribute("totalPrice", totalPrice);

        return "shop/cart/index";
    }

    // カート内の商品数量を変更する
    @PostMapping("/update")
    public String updateQuantity(
            @RequestParam Integer cartId,
            @RequestParam Integer quantity,
            RedirectAttributes redirectAttributes) {

        Integer userId = getCurrentUserId();

        try {
            cartService.updateQuantity(userId, cartId, quantity);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "数量を変更しました。");

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/cart";
    }

    // 非同期通信による数量変更
    @PostMapping("/update/ajax")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateQuantityAjax(
            @RequestParam Integer cartId,
            @RequestParam Integer quantity) {

        Integer userId = getCurrentUserId();

        try {
            cartService.updateQuantity(userId, cartId, quantity);

        } catch (IllegalArgumentException | IllegalStateException e) {

            return createErrorResponse(e.getMessage());
        }

        return createCartResponse(userId, "数量を変更しました。");
    }

    // カート内の商品を削除する
    @PostMapping("/delete")
    public String deleteCart(
            @RequestParam Integer cartId,
            RedirectAttributes redirectAttributes) {

        Integer userId = getCurrentUserId();

        try {
            cartService.deleteCart(userId, cartId);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "商品を削除しました。");

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/cart";
    }

    // 非同期通信による商品削除
    @PostMapping("/delete/ajax")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteCartAjax(
            @RequestParam Integer cartId) {

        Integer userId = getCurrentUserId();

        try {
            cartService.deleteCart(userId, cartId);

        } catch (IllegalArgumentException | IllegalStateException e) {

            return createErrorResponse(e.getMessage());
        }

        return createCartResponse(
                userId, "カートから削除しました");
    }

    // 最新のカート情報をレスポンスとして返す
    private ResponseEntity<Map<String, Object>> createCartResponse(
            Integer userId, String message) {

        // 最新のカート一覧を取得
        List<Cart> cartList = cartService.getCartList(userId);

        // 商品点数と合計金額を計算
        long totalQuantity = cartService.getTotalQuantity(cartList);
        long totalPrice = cartService.getTotalPrice(cartList);

        // 商品ごとの数量と小計を取得
        List<Map<String, Object>> items = cartList.stream()
                .map(cart -> Map.<String, Object> of(
                        "cartId", cart.getCartId(),
                        "quantity", cart.getQuantity(),
                        "subtotal",
                        (long) cart.getProduct().getPrice()
                                * cart.getQuantity()))
                .toList();

        // 最新のカート情報を返す
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", message,
                "cartCount", totalQuantity,
                "totalQuantity", totalQuantity,
                "totalPrice", totalPrice,
                "empty", cartList.isEmpty(),
                "items", items));
    }

    // エラー情報をレスポンスとして返す
    private ResponseEntity<Map<String, Object>> createErrorResponse(
            String message) {

        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", message != null
                        ? message
                        : "処理に失敗しました。"));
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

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

        // ログイン中の会員IDを取得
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

        // ログイン中の会員IDを取得
        Integer userId = getCurrentUserId();

        try {
            // カートに商品を追加
            cartService.addCart(userId, productId, quantity);

        } catch (IllegalArgumentException | IllegalStateException e) {

            // 商品追加失敗時のレスポンスを返す
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()));

        } catch (ArithmeticException e) {

            // 数量が数値の上限を超えた場合
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "これ以上商品を追加できません。"));
        }

        // 最新のカート一覧を取得
        List<Cart> cartList = cartService.getCartList(userId);

        // カート内の商品点数を計算
        long cartCount = cartService.getTotalQuantity(cartList);

        // 商品追加成功時のレスポンスを返す
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "カートに追加しました（" + quantity + "点）",
                "cartCount", cartCount));
    }

    // カート一覧画面を表示する
    @GetMapping
    public String showCart(Model model) {

        // ログイン中の会員IDを取得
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

        // ログイン中の会員IDを取得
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

    // カート内の商品を削除する
    @PostMapping("/delete")
    public String deleteCart(
            @RequestParam Integer cartId,
            RedirectAttributes redirectAttributes) {

        // ログイン中の会員IDを取得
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

    // ログイン中の会員IDを取得
    private Integer getCurrentUserId() {

        return CurrentUser.get()
                .filter(user -> user.getRole() == LoginUserDetails.Role.MEMBER)
                .map(LoginUserDetails::getId)
                .orElseThrow(() -> new AccessDeniedException(
                        "会員ログインが必要です。"));
    }
}

package com.recurrent.projectB.shop.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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

        // TODO ローカル動作確認用。認証機能完成後に変更
        Integer userId = 1;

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

    // カート一覧画面を表示する
    @GetMapping
    public String showCart(Model model) {

        // 仮の会員ID（ログイン連携後に変更）
        Integer userId = 1;

        // カート一覧を取得
        List<Cart> cartList = cartService.getCartList(userId);

        // 商品点数と合計金額を計算
        long totalQuantity = cartService.getTotalQuantity(cartList);
        long totalPrice = cartService.getTotalPrice(cartList);

        // 画面にデータを渡す
        model.addAttribute("cartList", cartList);
        model.addAttribute("totalQuantity", totalQuantity);
        model.addAttribute("totalPrice", totalPrice);

        return "shop/cart";
    }

    // カート内の商品数量を変更する
    @PostMapping("/update")
    public String updateQuantity(@RequestParam Integer cartId,
            @RequestParam Integer quantity,
            RedirectAttributes redirectAttributes) {

        // 仮の会員ID（ログイン連携後に変更）
        Integer userId = 1;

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
    public String deleteCart(@RequestParam Integer cartId,
            RedirectAttributes redirectAttributes) {

        // 仮の会員ID（ログイン連携後に変更）
        Integer userId = 1;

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

}

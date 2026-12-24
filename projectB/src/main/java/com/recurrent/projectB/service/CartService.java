package com.recurrent.projectB.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.entity.Cart;
import com.recurrent.projectB.entity.Product;
import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.repository.CartRepository;
import com.recurrent.projectB.repository.ProductRepository;
import com.recurrent.projectB.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    /** 1商品あたりカートに入れられる上限数（超えた分は自動で上限数に調整する） */
    public static final int MAX_QUANTITY_PER_ITEM = 50;

    // カート追加
    // 戻り値：実際にカートへ追加した数量（上限で調整した場合は調整後の数）
    @Transactional
    public int addCart(Integer userId, Integer productId,
            Integer quantity) {

        // 数量チェック
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "数量は1以上を指定してください。");
        }

        // 会員情報を排他ロック付きで取得
        User user = lockActiveUser(userId);

        // 商品情報取得
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "商品が見つかりません。"));

        // 販売ステータスチェック
        if (!"販売中".equals(product.getSalesStatus())) {
            throw new IllegalStateException(
                    "現在、この商品は購入できません。");
        }

        // 既存カート情報取得
        Optional<Cart> existingCart = cartRepository.findByUserUserIdAndProductProductId(
                userId, productId);

        Cart cart;
        int currentQuantity;

        if (existingCart.isPresent()) {

            // 既にカートに存在する場合は数量を加算
            cart = existingCart.get();
            currentQuantity = cart.getQuantity();

        } else {

            // カートに存在しない場合は新規登録
            cart = new Cart();

            cart.setUser(user);
            cart.setProduct(product);
            currentQuantity = 0;
        }

        // 加算後の数量（上限を超えた分は上限数に調整）
        int newQuantity = (int) Math.min(
                (long) currentQuantity + quantity, MAX_QUANTITY_PER_ITEM);

        // すでに上限数入っている場合は追加しない
        if (newQuantity <= currentQuantity) {
            throw new IllegalStateException(
                    "この商品はカートに上限の" + MAX_QUANTITY_PER_ITEM
                            + "個が入っているため、これ以上追加できません。");
        }

        cart.setQuantity(newQuantity);

        // カート情報保存
        cartRepository.save(cart);

        // 実際に追加した数量
        return newQuantity - currentQuantity;
    }

    // カート一覧取得
    @Transactional(readOnly = true)
    public List<Cart> getCartList(Integer userId) {

        return cartRepository.findByUserUserId(userId);
    }

    // カート内の商品数量を変更する
    @Transactional
    public void updateQuantity(Integer userId, Integer cartId,
            Integer quantity) {

        // 数量チェック
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "数量は1以上を指定してください。");
        }

        // 会員情報を排他ロック付きで取得
        lockActiveUser(userId);

        // ログイン会員本人のカート情報を取得
        Cart cart = cartRepository
                .findByCartIdAndUserUserId(cartId, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "カート情報が見つかりません。"));

        // 数量を変更（上限を超えた分は上限数に調整）
        int newQuantity = Math.min(quantity, MAX_QUANTITY_PER_ITEM);
        cart.setQuantity(newQuantity);

        // 保存
        cartRepository.save(cart);
    }

    // カート内の商品を削除する
    @Transactional
    public void deleteCart(Integer userId, Integer cartId) {

        // 会員情報を排他ロック付きで取得
        lockActiveUser(userId);

        // ログイン会員本人のカート情報を取得
        Cart cart = cartRepository
                .findByCartIdAndUserUserId(cartId, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "カート情報が見つかりません。"));

        // カート内の商品を削除
        cartRepository.delete(cart);
    }

    // カート内の商品点数を計算する
    public long getTotalQuantity(List<Cart> cartList) {

        return cartList.stream()
                .mapToLong(cart -> cart.getQuantity())
                .sum();
    }

    // カート内の合計金額を計算する
    public long getTotalPrice(List<Cart> cartList) {

        return cartList.stream()
                .mapToLong(cart -> (long) cart.getProduct().getPrice()
                        * cart.getQuantity())
                .sum();
    }

    // 有効な会員情報を排他ロック付きで取得する
    private User lockActiveUser(Integer userId) {

        // 会員情報を排他ロック付きで取得
        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "会員情報が見つかりません。"));

        // 会員ステータスチェック
        if (!User.STATUS_ACTIVE.equals(user.getStatus())) {
            throw new IllegalStateException(
                    "利用できないアカウントです。");
        }

        return user;
    }
}
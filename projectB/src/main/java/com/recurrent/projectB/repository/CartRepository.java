package com.recurrent.projectB.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectB.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, Integer> {

    // 会員IDから商品情報・都道府県情報を含むカート一覧を取得
    @EntityGraph(attributePaths = { "product", "product.prefecture" })
    List<Cart> findByUserUserId(Integer userId);

    // 会員IDと商品IDからカート情報を取得
    Optional<Cart> findByUserUserIdAndProductProductId(
            Integer userId, Integer productId);

    // カートIDと会員IDからカート情報を取得
    Optional<Cart> findByCartIdAndUserUserId(
            Integer cartId, Integer userId);
}

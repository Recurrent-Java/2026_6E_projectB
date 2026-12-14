package com.recurrent.projectB.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectB.entity.Carts;

public interface CartsRepository extends JpaRepository<Carts, Integer> {

    // 会員IDからカート一覧を取得
    List<Carts> findByUserUserId(Integer userId);

    // 会員IDと商品IDからカート情報を取得
    Optional<Carts> findByUserUserIdAndProductProductId(
            Integer userId, Integer productId);

    // カートIDと会員IDからカート情報を取得
    Optional<Carts> findByCartIdAndUserUserId(
            Integer cartId, Integer userId);
}

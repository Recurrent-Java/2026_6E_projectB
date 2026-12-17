package com.recurrent.projectB.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.recurrent.projectB.entity.ProductAllergen;
import com.recurrent.projectB.entity.ProductAllergen.ProductAllergenId;

@Repository
public interface ProductAllergenRepository extends JpaRepository<ProductAllergen, ProductAllergenId> {

    // 商品IDからアレルギー情報を取得
    List<ProductAllergen> findByProduct_ProductId(Integer productId);

    // アレルギーIDから商品との紐づけ情報を取得
    List<ProductAllergen> findByAllergen_AllergenId(Integer allergenId);

}
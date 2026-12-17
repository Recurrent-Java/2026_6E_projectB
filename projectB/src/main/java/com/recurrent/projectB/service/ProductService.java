package com.recurrent.projectB.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.recurrent.projectB.entity.Product;
import com.recurrent.projectB.entity.ProductAllergen;
import com.recurrent.projectB.repository.ProductAllergenRepository;
import com.recurrent.projectB.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    // 商品RepositoryのDI
    private final ProductRepository productRepository;

    // 商品アレルギーRepositoryのDI
    private final ProductAllergenRepository productAllergenRepository;


    // 販売中の商品一覧を取得
    public List<Product> findAllProducts() {

        return productRepository.findBySalesStatus("販売中");

    }


    // 地方IDから販売中の商品一覧を取得
    public List<Product> findProductsByRegionId(Integer regionId) {

        return productRepository
                .findByPrefecture_Region_RegionIdAndSalesStatus(
                        regionId, "販売中");

    }


    // 都道府県IDから販売中の商品一覧を取得
    public List<Product> findProductsByPrefectureId(Integer prefectureId) {

        return productRepository
                .findByPrefecture_PrefectureIdAndSalesStatus(
                        prefectureId, "販売中");

    }


    // カテゴリIDから販売中の商品一覧を取得
    public List<Product> findProductsByCategoryId(Integer categoryId) {

        return productRepository
                .findByCategory_CategoryIdAndSalesStatus(
                        categoryId, "販売中");

    }


    // キーワードから販売中の商品を検索
    public List<Product> searchProducts(String keyword) {

        // キーワードが未入力または空白の場合
        if (keyword == null || keyword.isBlank()) {
            return findAllProducts();
        }

        // 商品名の部分一致検索
        return productRepository
                .findByNameContainingAndSalesStatus(
                        keyword.strip(), "販売中");

    }


    // 販売中のおすすめ商品一覧を取得
    public List<Product> findRecommendedProducts() {

        return productRepository
                .findByIsRecommendedTrueAndSalesStatus("販売中");

    }


    // 販売中の新着商品を3件取得
    public List<Product> findNewProducts() {

        return productRepository
                .findTop3BySalesStatusOrderByCreatedAtDescProductIdDesc(
                        "販売中");

    }


    // 商品IDから販売中の商品詳細を取得
    public Product findProductById(Integer productId) {

        return productRepository.findById(productId)
                .filter(product -> "販売中".equals(product.getSalesStatus()))
                .orElse(null);

    }


    // 指定したアレルギー品目を含まない商品を取得
    public List<Product> findProductsExcludingAllergens(
            List<Integer> allergenIds) {

        // アレルギー品目が選択されていない場合
        if (allergenIds == null || allergenIds.isEmpty()) {

            // 通常の商品一覧を取得
            return findAllProducts();

        }

        // 指定されたアレルギー品目を除外して検索
        return productRepository
                .findProductsExcludingAllergens(allergenIds);

    }


    // 商品IDからアレルギー情報を取得
    public List<ProductAllergen> findProductAllergens(Integer productId) {

        return productAllergenRepository
                .findByProduct_ProductId(productId);

    }

}
package com.recurrent.projectB.service;

import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.recurrent.projectB.entity.Allergen;
import com.recurrent.projectB.entity.Category;
import com.recurrent.projectB.entity.Prefecture;
import com.recurrent.projectB.entity.Product;
import com.recurrent.projectB.entity.ProductAllergen;
import com.recurrent.projectB.entity.Region;
import com.recurrent.projectB.repository.AllergenRepository;
import com.recurrent.projectB.repository.CategoryRepository;
import com.recurrent.projectB.repository.PrefectureRepository;
import com.recurrent.projectB.repository.ProductAllergenRepository;
import com.recurrent.projectB.repository.ProductRepository;
import com.recurrent.projectB.repository.RegionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductAllergenRepository productAllergenRepository;
    private final CategoryRepository categoryRepository;
    private final AllergenRepository allergenRepository;
    private final RegionRepository regionRepository;
    private final PrefectureRepository prefectureRepository;

    // 販売中の商品一覧を取得
    public List<Product> findAllProducts() {
        return productRepository.findBySalesStatus("販売中");
    }

    // 地方別の商品一覧を取得
    public List<Product> findProductsByRegionId(Integer regionId) {
        return productRepository
                .findByPrefecture_Region_RegionIdAndSalesStatus(
                        regionId, "販売中");
    }

    // 都道府県別の商品一覧を取得
    public List<Product> findProductsByPrefectureId(Integer prefectureId) {
        return productRepository
                .findByPrefecture_PrefectureIdAndSalesStatus(
                        prefectureId, "販売中");
    }

    // カテゴリ別の商品一覧を取得
    public List<Product> findProductsByCategoryId(Integer categoryId) {
        return productRepository
                .findByCategory_CategoryIdAndSalesStatus(
                        categoryId, "販売中");
    }

    // 複数カテゴリの商品一覧を取得
    public List<Product> findProductsByCategoryIds(
            List<Integer> categoryIds) {

        if (categoryIds == null || categoryIds.isEmpty()) {
            return findAllProducts();
        }

        return productRepository
                .findByCategory_CategoryIdInAndSalesStatus(
                        categoryIds, "販売中");
    }

    // キーワード検索（初期設定はAND検索）
    public List<Product> searchProducts(String keyword) {
        return searchProducts(keyword, true);
    }

    // 複数キーワード検索（AND・OR）
    public List<Product> searchProducts(
            String keyword, boolean matchAll) {

        return filterByKeyword(
                findAllProducts(), keyword, matchAll);
    }

    // 商品一覧をキーワードで絞り込む
    private List<Product> filterByKeyword(
            List<Product> products,
            String keyword,
            boolean matchAll) {

        if (keyword == null || keyword.isBlank()) {
            return products;
        }

        // 全角スペースを半角スペースに変換
        String normalizedKeyword = keyword
                .replace('　', ' ')
                .strip()
                .toLowerCase(Locale.ROOT);

        if (normalizedKeyword.isBlank()) {
            return products;
        }

        // スペースでキーワードを分割
        String[] keywords = normalizedKeyword.split("\\s+");

        // AND検索
        if (matchAll) {
            return products.stream()
                    .filter(product -> Arrays.stream(keywords)
                            .allMatch(word -> containsKeyword(product, word)))
                    .toList();
        }

        // OR検索
        return products.stream()
                .filter(product -> Arrays.stream(keywords)
                        .anyMatch(word -> containsKeyword(product, word)))
                .toList();
    }

    // 商品情報にキーワードが含まれているか確認
    private boolean containsKeyword(
            Product product, String keyword) {

        return containsText(product.getName(), keyword)
                || containsText(product.getDescription(), keyword)
                || containsText(product.getIngredients(), keyword);
    }

    // nullを考慮した部分一致検索
    private boolean containsText(
            String text, String keyword) {

        return text != null
                && text.toLowerCase(Locale.ROOT).contains(keyword);
    }

    // おすすめ商品の絞り込み
    public List<Product> findRecommendedProducts() {
        return productRepository
                .findByIsRecommendedTrueAndSalesStatus("販売中");
    }

    // 新着商品を取得
    public List<Product> findNewProducts() {
        return productRepository
                .findTop3BySalesStatusOrderByCreatedAtDescProductIdDesc(
                        "販売中");
    }

    // NEW表示に使用する商品ID一覧を取得
    public List<Integer> findNewProductIds() {
        return findNewProducts()
                .stream()
                .map(Product::getProductId)
                .toList();
    }

    // 販売中の商品をIDで取得
    public Product findProductById(Integer productId) {
        return productRepository.findById(productId)
                .filter(product -> "販売中".equals(product.getSalesStatus()))
                .orElse(null);
    }

    // 商品詳細を取得（販売停止中の商品も含む）
    public Product findProductDetailById(Integer productId) {
        return productRepository.findById(productId)
                .orElse(null);
    }

    // 指定されたアレルギーを含む商品を除外
    public List<Product> findProductsExcludingAllergens(
            List<Integer> allergenIds) {

        if (allergenIds == null || allergenIds.isEmpty()) {
            return findAllProducts();
        }

        return productRepository
                .findProductsExcludingAllergens(allergenIds);
    }

    // 商品に登録されているアレルギー情報を取得
    public List<ProductAllergen> findProductAllergens(
            Integer productId) {

        return productAllergenRepository
                .findByProduct_ProductId(productId);
    }

    // カテゴリ一覧を取得
    public List<Category> findAllCategories() {
        return categoryRepository.findAllByOrderByCategoryIdAsc();
    }

    // 複数条件を組み合わせた商品検索
    public List<Product> searchProductsByConditions(
            String keyword,
            boolean matchAll,
            List<Integer> categoryIds,
            List<Integer> allergenIds,
            Integer regionId) {

        // 販売中の商品を取得し、
        // アレルギーの除外条件があれば適用
        List<Product> products = findProductsExcludingAllergens(allergenIds);

        // キーワードで絞り込み
        products = filterByKeyword(
                products, keyword, matchAll);

        // カテゴリで絞り込み
        if (categoryIds != null && !categoryIds.isEmpty()) {

            products = products.stream()
                    .filter(product -> categoryIds.contains(
                            product.getCategory().getCategoryId()))
                    .toList();
        }

        // 地方で絞り込み
        if (regionId != null) {

            products = products.stream()
                    .filter(product -> regionId.equals(
                            product.getPrefecture()
                                    .getRegion()
                                    .getRegionId()))
                    .toList();
        }

        return products;
    }

    // 商品の並び替え
    public List<Product> sortProducts(
            List<Product> products, String sort) {

        // 並び順が未指定の場合
        if (sort == null || sort.isBlank()) {
            sort = "recommended";
        }

        switch (sort) {

            // 価格の安い順
            case "priceAsc":

                return products.stream()
                        .sorted(Comparator
                                .comparing(Product::getPrice)
                                .thenComparing(Product::getProductId))
                        .toList();

            // 価格の高い順
            case "priceDesc":

                return products.stream()
                        .sorted(Comparator
                                .comparing(Product::getPrice)
                                .reversed()
                                .thenComparing(Product::getProductId))
                        .toList();

            // 新着順
            case "newest":

                return products.stream()
                        .sorted(Comparator
                                .comparing(
                                        Product::getCreatedAt,
                                        Comparator.nullsLast(
                                                Comparator.reverseOrder()))
                                .thenComparing(
                                        Product::getProductId,
                                        Comparator.reverseOrder()))
                        .toList();

            // おすすめ順（初期設定）
            default:

                List<Integer> recommendedIds = findRecommendedProducts().stream()
                        .map(Product::getProductId)
                        .toList();

                return products.stream()
                        .sorted(Comparator
                                .comparing((Product product) -> !recommendedIds.contains(
                                        product.getProductId()))
                                .thenComparing(Product::getProductId))
                        .toList();
        }
    }

    // 関連商品を最大3件取得
    public List<Product> findRelatedProducts(Integer productId) {

        // 商品IDが指定されていない場合
        if (productId == null) {
            return List.of();
        }

        // 閲覧中の商品を取得
        Product product = findProductDetailById(productId);

        // 商品が存在しない場合
        if (product == null) {
            return List.of();
        }

        // 閲覧中の商品の地方IDを取得
        Integer regionId = product.getPrefecture()
                .getRegion()
                .getRegionId();

        // 閲覧中の商品のカテゴリIDを取得
        Integer categoryId = product.getCategory()
                .getCategoryId();

        // 販売中の商品から関連商品を取得
        return findAllProducts().stream()

                // 閲覧中の商品自身を除外
                .filter(p -> !productId.equals(p.getProductId()))

                // 同じ地方、または同じカテゴリの商品に絞る
                .filter(p -> regionId.equals(
                        p.getPrefecture().getRegion().getRegionId())
                        || categoryId.equals(
                                p.getCategory().getCategoryId()))

                // 同じ地方の商品を優先
                .sorted(Comparator
                        .comparing((Product p) -> !regionId.equals(
                                p.getPrefecture()
                                        .getRegion()
                                        .getRegionId()))
                        .thenComparing(Product::getProductId))

                // 最大3件に制限
                .limit(3)

                .toList();
    }

    // アレルギー品目一覧を取得
    public List<Allergen> findAllAllergens() {

        return allergenRepository
                .findAllByOrderByAllergenTypeAscAllergenIdAsc();
    }

    // 特定原材料区分からアレルギー品目を取得
    public List<Allergen> findAllergensByType(
            Integer allergenType) {

        return allergenRepository
                .findByAllergenTypeOrderByAllergenIdAsc(
                        allergenType);
    }

    // カテゴリ別の販売中の商品件数を取得
    public Map<Integer, Long> findCategoryCounts() {

        // カテゴリIDと商品件数を格納するMap
        Map<Integer, Long> categoryCounts = new LinkedHashMap<>();

        // カテゴリ一覧を取得
        List<Category> categories = findAllCategories();

        // カテゴリごとに商品件数を取得
        for (Category category : categories) {

            Integer categoryId = category.getCategoryId();

            long count = productRepository
                    .countByCategory_CategoryIdAndSalesStatus(
                            categoryId, "販売中");

            // カテゴリIDと商品件数を登録
            categoryCounts.put(categoryId, count);
        }

        return categoryCounts;
    }

    // アレルギー情報が未確認の商品の除外件数を取得
    public long countExcludedUnknownAllergyProducts(
            String keyword,
            boolean matchAll,
            List<Integer> categoryIds,
            List<Integer> allergenIds,
            Integer regionId) {

        // アレルギー除外条件が指定されていない場合
        if (allergenIds == null || allergenIds.isEmpty()) {
            return 0;
        }

        // アレルギー以外の検索条件に合う商品を取得
        List<Product> products = searchProductsByConditions(
                keyword,
                matchAll,
                categoryIds,
                null,
                regionId);

        // アレルギー情報が確認済みでない商品を数える
        return products.stream()
                .filter(product -> !"確認済み".equals(product.getAllergyStatus()))
                .count();
    }

    // おすすめ商品の条件も含めた複合検索
    public List<Product> searchProductsByConditions(
            String keyword,
            boolean matchAll,
            List<Integer> categoryIds,
            List<Integer> allergenIds,
            Integer regionId,
            boolean recommendedOnly) {

        // 既存の複合検索メソッドを呼び出す
        List<Product> products = searchProductsByConditions(
                keyword,
                matchAll,
                categoryIds,
                allergenIds,
                regionId);

        // おすすめ商品のみを表示する場合
        if (recommendedOnly) {

            // おすすめ商品IDを取得
            List<Integer> recommendedIds = findRecommendedProducts().stream()
                    .map(Product::getProductId)
                    .toList();

            // おすすめ商品だけに絞り込む
            products = products.stream()
                    .filter(product -> recommendedIds.contains(
                            product.getProductId()))
                    .toList();
        }

        return products;
    }

    // おすすめ条件を含めたアレルギー未確認商品の除外件数
    public long countExcludedUnknownAllergyProducts(
            String keyword,
            boolean matchAll,
            List<Integer> categoryIds,
            List<Integer> allergenIds,
            Integer regionId,
            boolean recommendedOnly) {

        // アレルギー除外条件がない場合
        if (allergenIds == null || allergenIds.isEmpty()) {
            return 0;
        }

        // アレルギー以外の検索条件に合う商品を取得
        List<Product> products = searchProductsByConditions(
                keyword,
                matchAll,
                categoryIds,
                null,
                regionId,
                recommendedOnly);

        // アレルギー情報が確認済みでない商品を数える
        return products.stream()
                .filter(product -> !"確認済み".equals(product.getAllergyStatus()))
                .count();
    }

    // 地方一覧を取得
    public List<Region> findAllRegions() {
        return regionRepository.findAllByOrderByRegionIdAsc();
    }

    // 都道府県をIDで取得（ない場合は null）
    public Prefecture findPrefectureById(Integer prefectureId) {
        return prefectureRepository.findById(prefectureId).orElse(null);
    }
}
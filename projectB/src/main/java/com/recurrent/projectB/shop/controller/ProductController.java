package com.recurrent.projectB.shop.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.recurrent.projectB.entity.Product;
import com.recurrent.projectB.entity.ProductAllergen;
import com.recurrent.projectB.service.ProductService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    // 商品ServiceのDI
    private final ProductService productService;


    // 販売中の商品一覧を表示
    @GetMapping
    public String showProductList(Model model) {

        // 販売中の商品一覧を取得
        List<Product> products = productService.findAllProducts();

        // 販売中のおすすめ商品一覧を取得
        List<Product> recommendedProducts = productService.findRecommendedProducts();

        // 販売中の新着商品を3件取得
        List<Product> newProducts = productService.findNewProducts();

        // 新着商品の商品ID一覧を作成
        List<Integer> newProductIds = new ArrayList<>();

        // 新着商品から商品IDを取得
        for (Product product : newProducts) {
            newProductIds.add(product.getProductId());
        }

        // 商品一覧をHTMLに渡す
        model.addAttribute("products", products);

        // おすすめ商品一覧をHTMLに渡す
        model.addAttribute("recommendedProducts", recommendedProducts);

        // 新着商品の商品ID一覧をHTMLに渡す
        model.addAttribute("newProductIds", newProductIds);

        // 商品一覧画面に遷移
        return "products/index";

    }


    // 地方別の商品一覧を表示
    @GetMapping("/region/{regionId}")
    public String showProductsByRegion(
            @PathVariable("regionId") Integer regionId, Model model) {

        // 地方IDから販売中の商品一覧を取得
        List<Product> products = productService.findProductsByRegionId(regionId);

        // 商品一覧をHTMLに渡す
        model.addAttribute("products", products);

        // 選択された地方IDをHTMLに渡す
        model.addAttribute("regionId", regionId);

        // 地方別ページに遷移
        return "products/region";

    }


    // 都道府県別の商品一覧を表示
    @GetMapping("/prefecture/{prefectureId}")
    public String showProductsByPrefecture(
            @PathVariable("prefectureId") Integer prefectureId, Model model) {

        // 都道府県IDから販売中の商品一覧を取得
        List<Product> products = productService.findProductsByPrefectureId(prefectureId);

        // 商品一覧をHTMLに渡す
        model.addAttribute("products", products);

        // 選択された都道府県IDをHTMLに渡す
        model.addAttribute("prefectureId", prefectureId);

        // 都道府県別ページに遷移
        return "products/prefecture";

    }


    // カテゴリ別の商品一覧を表示
    @GetMapping("/category/{categoryId}")
    public String showProductsByCategory(
            @PathVariable("categoryId") Integer categoryId, Model model) {

        // カテゴリIDから販売中の商品一覧を取得
        List<Product> products = productService.findProductsByCategoryId(categoryId);

        // 商品一覧をHTMLに渡す
        model.addAttribute("products", products);

        // 選択されたカテゴリIDをHTMLに渡す
        model.addAttribute("categoryId", categoryId);

        // 商品一覧画面に遷移
        return "products/index";

    }


    // キーワードから商品を検索
    @GetMapping("/search")
    public String searchProducts(
            @RequestParam(name = "keyword", required = false) String keyword,
            Model model) {

        // キーワードから販売中の商品一覧を取得
        List<Product> products = productService.searchProducts(keyword);

        // 検索結果をHTMLに渡す
        model.addAttribute("products", products);

        // 入力されたキーワードをHTMLに渡す
        model.addAttribute("keyword", keyword);

        // 商品一覧画面に遷移
        return "products/index";

    }


    // 商品詳細画面を表示
    @GetMapping("/{productId}")
    public String showProductDetail(
            @PathVariable("productId") Integer productId, Model model) {

        // 商品IDから販売中の商品情報を取得
        Product product = productService.findProductById(productId);

        // 商品が存在しない、または販売中ではない場合
        if (product == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "商品が見つかりません");
        }

        // 商品IDからアレルギー情報を取得
        List<ProductAllergen> productAllergens =
                productService.findProductAllergens(productId);

        // 商品情報をHTMLに渡す
        model.addAttribute("product", product);

        // アレルギー情報をHTMLに渡す
        model.addAttribute("productAllergens", productAllergens);

        // 商品詳細画面に遷移
        return "products/detail";

    }


    // アレルギー品目を除外して商品を検索
    @GetMapping("/allergy")
    public String searchByAllergens(
            @RequestParam(name = "allergenIds", required = false)
            List<Integer> allergenIds, Model model) {

        // 指定されたアレルギー品目を除外して商品を取得
        List<Product> products =
                productService.findProductsExcludingAllergens(allergenIds);

        // 検索結果をHTMLに渡す
        model.addAttribute("products", products);

        // 選択されたアレルギーIDをHTMLに渡す
        model.addAttribute("allergenIds", allergenIds);

        // 商品一覧画面に遷移
        return "products/index";

    }

}
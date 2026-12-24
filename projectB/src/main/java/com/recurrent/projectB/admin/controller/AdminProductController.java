package com.recurrent.projectB.admin.controller;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectB.admin.form.ProductForm;
import com.recurrent.projectB.entity.Allergen;
import com.recurrent.projectB.entity.Category;
import com.recurrent.projectB.entity.Prefecture;
import com.recurrent.projectB.entity.Product;
import com.recurrent.projectB.service.AdminProductService;
import com.recurrent.projectB.service.AreaService;
import com.recurrent.projectB.service.AreaService.RegionItem;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

  private static final String DEFAULT_DELIVERY_ESTIMATE =
          "ご注文から3〜5日";

  private final AdminProductService adminProductService;
  private final AreaService areaService;

    // 共通：ログイン中の管理者名を取得
    @ModelAttribute("adminName")
    public String getAdminName(Principal principal) {

        return principal == null ? "" : principal.getName();
    }

    // 共通：カテゴリ一覧を取得
    @ModelAttribute("categories")
    public List<Category> getCategories() {

        return adminProductService.findAllCategories();
    }

    // 共通：地方一覧を取得
    @ModelAttribute("regions")
    public List<RegionItem> getRegions() {

        return areaService.findRegions();
    }

    // 共通：都道府県一覧を取得
    @ModelAttribute("prefectures")
    public List<Prefecture> getPrefectures() {

        return adminProductService.findAllPrefectures();
    }

    // 共通：アレルギー品目一覧を取得
    @ModelAttribute("allergens")
    public List<Allergen> getAllergens() {

        return adminProductService.findAllAllergens();
    }

    // 商品管理一覧・検索画面
    @GetMapping
    public String showProductList(

            @RequestParam(name = "keyword", required = false) String keyword,

            @RequestParam(name = "categoryId", required = false) Integer categoryId,

            @RequestParam(name = "regionId", required = false) Integer regionId,

            @RequestParam(name = "salesStatus", required = false) String salesStatus,

            Model model) {

        // 商品一覧を検索
        List<Product> products = adminProductService.searchProducts(
                keyword,
                categoryId,
                regionId,
                salesStatus);

        // 商品一覧を画面に渡す
        model.addAttribute("products", products);
        model.addAttribute("productCount", products.size());

        // 商品ごとの投票数を画面に渡す
        model.addAttribute(
                "voteCounts",
                adminProductService.findVoteCounts());

        // 検索条件を画面に渡す
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("regionId", regionId);
        model.addAttribute("salesStatus", salesStatus);

        return "admin/product/list";
    }

    // お届け目安が未入力の場合は初期値を設定
    private static String normalizeEstimate(String value) {

        return value == null || value.isBlank()
                ? DEFAULT_DELIVERY_ESTIMATE
                : value.strip();
    }
    
    // 商品新規登録画面
    @GetMapping("/new")
    public String showRegisterForm(Model model) {

      ProductForm form = new ProductForm();
      form.setDeliveryEstimate(DEFAULT_DELIVERY_ESTIMATE);

      model.addAttribute("productForm", form);

        return "admin/product/form";
    }

    // 商品新規登録処理
    @PostMapping("/new")
    public String registerProduct(

            @Valid @ModelAttribute("productForm") ProductForm form,

            BindingResult bindingResult,

            RedirectAttributes redirectAttributes) {

        // 新規登録時は商品IDと既存画像を設定しない
        form.setProductId(null);
        form.setImageUrl(null);

        // 画面にない項目の初期値を設定
        form.setStorage(null);
        form.setSommelierComment(null);
        form.setFacilityNotice(null);
        form.setRecommended(false);

        // 入力エラーがある場合
        if (bindingResult.hasErrors()) {

            return "admin/product/form";
        }

        try {

          // お届け目安が未入力の場合は初期値を設定
          form.setDeliveryEstimate(
                  normalizeEstimate(form.getDeliveryEstimate()));

          // 商品を登録
          adminProductService.registerProduct(form);

        } catch (IllegalArgumentException e) {

            // 登録内容に問題がある場合
            bindingResult.reject(
                    "productError", e.getMessage());

            return "admin/product/form";
        }

        // 登録完了メッセージ
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "商品を登録しました。");

        return "redirect:/admin/products";
    }

    // 商品編集画面
    @GetMapping("/{productId}/edit")
    public String showEditForm(

            @PathVariable("productId") Integer productId,

            Model model) {

        // 商品が存在しない場合
        if (adminProductService.findProductById(productId) == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "商品が見つかりません。");
        }

        // 編集対象の商品情報を取得
        ProductForm form = adminProductService.findProductFormById(
                productId);

        // 編集画面に渡す
        model.addAttribute("productForm", form);

        return "admin/product/form";
    }

    // 商品更新処理
    @PostMapping("/{productId}/edit")
    public String updateProduct(

            @PathVariable("productId") Integer productId,

            @Valid @ModelAttribute("productForm") ProductForm form,

            BindingResult bindingResult,

            RedirectAttributes redirectAttributes) {

        // URLの商品IDをFormにセット
        form.setProductId(productId);

        // 編集対象の商品を取得
        Product product = adminProductService.findProductById(productId);

        // 商品が存在しない場合
        if (product == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "商品が見つかりません。");
        }

        // 登録済みの商品画像を維持する
        form.setImageUrl(product.getImageUrl());

        // 画面にない項目は既存の商品情報を引き継ぐ
        form.setStorage(product.getStorage());
        form.setSommelierComment(product.getSommelierComment());
        form.setFacilityNotice(product.getFacilityNotice());
        form.setRecommended(product.isRecommended());

        // 入力エラーがある場合
        if (bindingResult.hasErrors()) {

            return "admin/product/form";
        }

        try {

          // お届け目安が空欄の場合は初期値を設定
          // 項目自体が送信されなかった場合は既存値を維持
          String estimate = form.getDeliveryEstimate();

          form.setDeliveryEstimate(
                  estimate == null
                          ? product.getDeliveryEstimate()
                          : normalizeEstimate(estimate));

          // 商品情報を更新
          adminProductService.updateProduct(
                  productId, form);

        } catch (IllegalArgumentException e) {

            // 更新内容に問題がある場合
            bindingResult.reject(
                    "productError", e.getMessage());

            return "admin/product/form";
        }

        // 更新完了メッセージ
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "商品情報を更新しました。");

        return "redirect:/admin/products";
    }

    // 商品の販売停止・販売再開
    @PostMapping("/{productId}/status")
    public String changeSalesStatus(

            @PathVariable("productId") Integer productId,

            @RequestParam("salesStatus") String salesStatus,

            RedirectAttributes redirectAttributes) {

        try {

            // 販売ステータスを変更
            adminProductService.changeSalesStatus(
                    productId, salesStatus);

            // 販売停止の場合
            if ("販売停止".equals(salesStatus)) {

                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "商品の販売を停止しました。");

            } else {

                // 販売再開の場合
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "商品の販売を再開しました。");
            }

        } catch (IllegalArgumentException e) {

            // エラーメッセージ
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/admin/products";
    }

    // 商品の販売停止・販売再開（非同期通信用）
    @PostMapping(value = "/{productId}/status", headers = "X-Requested-With=XMLHttpRequest")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> changeSalesStatusAjax(
            @PathVariable("productId") Integer productId,
            @RequestParam("salesStatus") String salesStatus) {

        try {
            // 販売ステータスの確認
            if (!"販売中".equals(salesStatus)
                    && !"販売停止".equals(salesStatus)) {

                throw new IllegalArgumentException(
                        "販売状況が正しくありません。");
            }

            // 販売ステータスを変更
            adminProductService.changeSalesStatus(
                    productId, salesStatus);

            // 更新後の全商品の販売状況を取得
            Map<Integer, String> salesStatuses = new LinkedHashMap<>();

            for (Product product : adminProductService.findAllProducts()) {

                salesStatuses.put(
                        product.getProductId(),
                        product.getSalesStatus());
            }

            // 完了メッセージを設定
            String message = "販売停止".equals(salesStatus)
                    ? "商品の販売を停止しました。"
                    : "商品の販売を再開しました。";

            // 全商品の販売状況をJSONで返す
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "salesStatuses", salesStatuses,
                    "message", message));

        } catch (IllegalArgumentException e) {

            // エラー情報をJSONで返す
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()));
        }
    }

    // 商品の論理削除
    @PostMapping("/{productId}/delete")
    public String deleteProduct(

            @PathVariable("productId") Integer productId,

            RedirectAttributes redirectAttributes) {

        try {

            // 商品を論理削除
            adminProductService.deleteProduct(productId);

            // 削除完了メッセージ
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "商品を削除しました。");

        } catch (IllegalArgumentException e) {

            // エラーメッセージ
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        // 商品管理一覧画面へ戻る
        return "redirect:/admin/products";
    }

}
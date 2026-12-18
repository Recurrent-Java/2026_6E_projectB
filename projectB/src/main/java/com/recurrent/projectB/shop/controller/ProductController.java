package com.recurrent.projectB.shop.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.recurrent.projectB.entity.Allergen;
import com.recurrent.projectB.entity.Category;
import com.recurrent.projectB.entity.Product;
import com.recurrent.projectB.entity.ProductAllergen;
import com.recurrent.projectB.service.ProductService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

	private final ProductService productService;

	// 共通：カテゴリ一覧を取得
	@ModelAttribute("categories")
	public List<Category> getCategories() {
		return productService.findAllCategories();
	}

	// 共通：カテゴリ別商品件数を取得
	@ModelAttribute("categoryCounts")
	public Map<Integer, Long> getCategoryCounts() {
		return productService.findCategoryCounts();
	}

	// 共通：アレルギー品目一覧を取得
	@ModelAttribute("allergens")
	public List<Allergen> getAllergens() {
		return productService.findAllAllergens();
	}

	// 共通：NEW表示用の商品ID一覧を取得
	@ModelAttribute("newProductIds")
	public List<Integer> getNewProductIds() {
		return productService.findNewProductIds();
	}

	// 商品一覧・複数条件での絞り込み検索
	@GetMapping
	public String showProductList(

			@RequestParam(name = "keyword", required = false) String keyword,

			@RequestParam(name = "matchAll", defaultValue = "true") boolean matchAll,

			@RequestParam(name = "categoryIds", required = false) List<Integer> categoryIds,

			@RequestParam(name = "allergenIds", required = false) List<Integer> allergenIds,

			@RequestParam(name = "regionId", required = false) Integer regionId,

			@RequestParam(name = "recommended", defaultValue = "false") boolean recommendedOnly,

			@RequestParam(name = "sort", defaultValue = "recommended") String sort,

			Model model) {

		// 複数条件を組み合わせた商品検索
		List<Product> products = productService.searchProductsByConditions(
				keyword,
				matchAll,
				categoryIds,
				allergenIds,
				regionId,
				recommendedOnly);

		// 検索結果の並び替え
		products = productService.sortProducts(products, sort);

		// アレルギー情報未確認商品の除外件数を取得
		long excludedUnknownAllergyCount = productService.countExcludedUnknownAllergyProducts(
				keyword,
				matchAll,
				categoryIds,
				allergenIds,
				regionId,
				recommendedOnly);

		// 検索結果を画面に渡す
		model.addAttribute("products", products);
		model.addAttribute("productCount", products.size());

		// 検索条件を画面に渡す
		model.addAttribute("keyword", keyword);
		model.addAttribute("matchAll", matchAll);

		model.addAttribute("categoryIds",
				categoryIds == null ? List.of() : categoryIds);

		model.addAttribute("allergenIds",
				allergenIds == null ? List.of() : allergenIds);

		model.addAttribute("regionId", regionId);
		model.addAttribute("recommended", recommendedOnly);
		model.addAttribute("sort", sort);

		// 未確認商品の除外件数を画面に渡す
		model.addAttribute(
				"excludedUnknownAllergyCount",
				excludedUnknownAllergyCount);

		return "shop/product/list";
	}

	// 都道府県別の商品一覧画面
	@GetMapping("/prefecture/{prefectureId}")
	public String showProductsByPrefecture(

			@PathVariable("prefectureId") Integer prefectureId,

			Model model) {

		// 都道府県別の商品一覧を取得
		List<Product> products = productService.findProductsByPrefectureId(prefectureId);

		// 商品一覧と検索条件を画面に渡す
		model.addAttribute("products", products);
		model.addAttribute("prefectureId", prefectureId);
		model.addAttribute("productCount", products.size());

		// 共通の商品一覧画面で使用する初期値
		model.addAttribute("keyword", "");
		model.addAttribute("matchAll", true);
		model.addAttribute("categoryIds", List.of());
		model.addAttribute("allergenIds", List.of());
		model.addAttribute("regionId", null);
		model.addAttribute("recommended", false);
		model.addAttribute("sort", "recommended");
		model.addAttribute("excludedUnknownAllergyCount", 0L);

		return "shop/product/list";
	}

	// カテゴリ別の商品一覧画面
	@GetMapping("/category/{categoryId}")
	public String showProductsByCategory(

			@PathVariable("categoryId") Integer categoryId,

			Model model) {

		model.addAttribute("categoryId", categoryId);

		return showProductList(
				null,
				true,
				List.of(categoryId),
				null,
				null,
				false,
				"recommended",
				model);
	}

	// キーワード検索
	@GetMapping("/search")
	public String searchProducts(

			@RequestParam(name = "keyword", required = false) String keyword,

			Model model) {

		return showProductList(
				keyword,
				true,
				null,
				null,
				null,
				false,
				"recommended",
				model);
	}

	// おすすめ商品の一覧画面
	@GetMapping("/recommended")
	public String showRecommendedProducts(Model model) {

		return showProductList(
				null,
				true,
				null,
				null,
				null,
				true,
				"recommended",
				model);
	}

	// アレルギー除外検索
	@GetMapping("/allergy")
	public String searchByAllergy(

			@RequestParam(name = "allergenIds", required = false) List<Integer> allergenIds,

			Model model) {

		return showProductList(
				null,
				true,
				null,
				allergenIds,
				null,
				false,
				"recommended",
				model);
	}

	// 商品詳細画面
	@GetMapping("/{productId}")
	public String showProductDetail(

			@PathVariable("productId") Integer productId,

			Model model) {

		// 販売停止中の商品も含めて取得
		Product product = productService.findProductDetailById(productId);

		// 商品が存在しない場合
		if (product == null) {
			throw new ResponseStatusException(
					HttpStatus.NOT_FOUND,
					"商品が見つかりません。");
		}

		// 商品のアレルギー情報を取得
		List<ProductAllergen> productAllergens = productService.findProductAllergens(productId);

		// 関連商品を取得
		List<Product> relatedProducts = productService.findRelatedProducts(productId);

		// データを画面に渡す
		model.addAttribute("product", product);
		model.addAttribute("productAllergens", productAllergens);
		model.addAttribute("relatedProducts", relatedProducts);

		return "shop/product/detail";
	}

}
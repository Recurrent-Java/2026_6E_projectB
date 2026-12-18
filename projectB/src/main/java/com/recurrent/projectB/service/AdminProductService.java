package com.recurrent.projectB.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.admin.form.ProductForm;
import com.recurrent.projectB.entity.Allergen;
import com.recurrent.projectB.entity.Category;
import com.recurrent.projectB.entity.Prefecture;
import com.recurrent.projectB.entity.Product;
import com.recurrent.projectB.entity.ProductAllergen;
import com.recurrent.projectB.repository.AllergenRepository;
import com.recurrent.projectB.repository.CategoryRepository;
import com.recurrent.projectB.repository.PrefectureRepository;
import com.recurrent.projectB.repository.ProductAllergenRepository;
import com.recurrent.projectB.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminProductService {

	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;
	private final PrefectureRepository prefectureRepository;
	private final AllergenRepository allergenRepository;
	private final ProductAllergenRepository productAllergenRepository;

	// 管理者用：全商品の一覧を取得
	public List<Product> findAllProducts() {

		return productRepository.findAll(
				Sort.by(Sort.Direction.ASC, "productId"));
	}

	// 管理者用：商品IDから商品を取得
	public Product findProductById(Integer productId) {

		return productRepository.findById(productId)
				.orElse(null);
	}

	// 管理者用：複数条件で商品を検索
	public List<Product> searchProducts(
			String keyword,
			Integer categoryId,
			Integer regionId,
			String salesStatus) {

		List<Product> products = findAllProducts();

		// 商品名による検索
		if (keyword != null && !keyword.isBlank()) {

			String word = keyword.strip()
					.toLowerCase(Locale.ROOT);

			products = products.stream()
					.filter(product -> product.getName() != null
							&& product.getName()
									.toLowerCase(Locale.ROOT)
									.contains(word))
					.toList();
		}

		// カテゴリで絞り込み
		if (categoryId != null) {

			products = products.stream()
					.filter(product -> categoryId.equals(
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

		// 販売状況で絞り込み
		if (salesStatus != null && !salesStatus.isBlank()) {

			products = products.stream()
					.filter(product -> salesStatus.equals(
							product.getSalesStatus()))
					.toList();
		}

		return products;
	}

	// 商品新規登録
	@Transactional
	public Product registerProduct(ProductForm form) {

		// 新しい商品Entityを作成
		Product product = new Product();

		// Formの入力内容をEntityにセット
		applyFormToProduct(form, product);

		// 商品を保存
		Product savedProduct = productRepository.save(product);

		// 商品アレルギー情報を保存
		saveProductAllergens(
				savedProduct, form.getAllergenIds());

		return savedProduct;
	}

	// Formの入力内容を商品Entityにセット
	private void applyFormToProduct(
			ProductForm form, Product product) {

		// カテゴリを取得
		Category category = categoryRepository
				.findById(form.getCategoryId())
				.orElseThrow(() -> new IllegalArgumentException(
						"カテゴリが存在しません。"));

		// 都道府県を取得
		Prefecture prefecture = prefectureRepository
				.findById(form.getPrefectureId())
				.orElseThrow(() -> new IllegalArgumentException(
						"都道府県が存在しません。"));

		// 商品情報をセット
		product.setCategory(category);
		product.setPrefecture(prefecture);
		product.setName(form.getName());
		product.setImageUrl(form.getImageUrl());
		product.setPrice(form.getPrice());
		product.setDescription(form.getDescription());
		product.setIngredients(form.getIngredients());
		product.setSalesStatus(form.getSalesStatus());
		product.setAllergyStatus(form.getAllergyStatus());
		product.setRecommended(form.isRecommended());
		product.setContent(form.getContent());
		product.setStorage(form.getStorage());
		product.setShelfLife(form.getShelfLife());
		product.setDeliveryEstimate(form.getDeliveryEstimate());
		product.setShippingMethod(form.getShippingMethod());
		product.setSommelierComment(form.getSommelierComment());
		product.setFacilityNotice(form.getFacilityNotice());
	}

	// 商品アレルギー情報を保存
	private void saveProductAllergens(
			Product product, List<Integer> allergenIds) {

		// アレルギー品目が未選択の場合
		if (allergenIds == null || allergenIds.isEmpty()) {
			return;
		}

		// 重複するアレルギーIDを除外
		List<Integer> distinctIds = allergenIds.stream()
				.distinct()
				.toList();

		// 選択されたアレルギー品目を登録
		for (Integer allergenId : distinctIds) {

			if (allergenId == null) {
				throw new IllegalArgumentException(
						"アレルギーIDが正しくありません。");
			}

			// アレルギー品目を取得
			Allergen allergen = allergenRepository
					.findById(allergenId)
					.orElseThrow(() -> new IllegalArgumentException(
							"アレルギー品目が存在しません。"));

			// 商品とアレルギー品目を紐付ける
			ProductAllergen productAllergen = new ProductAllergen();

			productAllergen.setProduct(product);
			productAllergen.setAllergen(allergen);

			// 商品アレルギー情報を保存
			productAllergenRepository.save(productAllergen);
		}
	}

	// 編集画面用の商品情報を取得
	@Transactional(readOnly = true)
	public ProductForm findProductFormById(Integer productId) {

		// 編集対象の商品を取得
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new IllegalArgumentException(
						"商品が存在しません。"));

		// 編集画面用のFormを作成
		ProductForm form = new ProductForm();

		// 商品情報をFormにセット
		form.setProductId(product.getProductId());
		form.setCategoryId(product.getCategory().getCategoryId());
		form.setPrefectureId(product.getPrefecture().getPrefectureId());
		form.setName(product.getName());
		form.setImageUrl(product.getImageUrl());
		form.setPrice(product.getPrice());
		form.setDescription(product.getDescription());
		form.setIngredients(product.getIngredients());
		form.setSalesStatus(product.getSalesStatus());
		form.setAllergyStatus(product.getAllergyStatus());
		form.setRecommended(product.isRecommended());
		form.setContent(product.getContent());
		form.setStorage(product.getStorage());
		form.setShelfLife(product.getShelfLife());
		form.setDeliveryEstimate(product.getDeliveryEstimate());
		form.setShippingMethod(product.getShippingMethod());
		form.setSommelierComment(product.getSommelierComment());
		form.setFacilityNotice(product.getFacilityNotice());

		// 登録済みのアレルギー品目ID一覧を取得
		List<Integer> allergenIds = productAllergenRepository
				.findByProduct_ProductId(productId)
				.stream()
				.map(pa -> pa.getAllergen().getAllergenId())
				.toList();

		// アレルギー品目ID一覧をFormにセット
		form.setAllergenIds(new ArrayList<>(allergenIds));

		return form;
	}

	// 商品情報を更新
	@Transactional
	public Product updateProduct(
			Integer productId, ProductForm form) {

		// 更新対象の商品を取得
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new IllegalArgumentException(
						"商品が存在しません。"));

		// Formの入力内容を既存のEntityにセット
		applyFormToProduct(form, product);

		// 商品情報を更新
		Product updatedProduct = productRepository.save(product);

		// 既存の商品アレルギー情報を取得
		List<ProductAllergen> oldAllergens = productAllergenRepository
				.findByProduct_ProductId(productId);

		// 古いアレルギー情報の紐付けを削除
		productAllergenRepository.deleteAll(oldAllergens);

		// 削除処理をDBに反映
		productAllergenRepository.flush();

		// 新しいアレルギー情報を保存
		saveProductAllergens(
				updatedProduct, form.getAllergenIds());

		return updatedProduct;
	}

	// 商品の販売ステータスを変更
	@Transactional
	public Product changeSalesStatus(
			Integer productId, String salesStatus) {

		// 販売ステータスのチェック
		if (!"販売中".equals(salesStatus)
				&& !"販売停止".equals(salesStatus)) {

			throw new IllegalArgumentException(
					"販売状況が正しくありません。");
		}

		// 対象商品を取得
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new IllegalArgumentException(
						"商品が存在しません。"));

		// 販売ステータスを変更
		product.setSalesStatus(salesStatus);

		// 更新内容を保存
		return productRepository.save(product);
	}

	// カテゴリ一覧を取得
	public List<Category> findAllCategories() {

		return categoryRepository
				.findAllByOrderByCategoryIdAsc();
	}

	// 都道府県一覧をIDの昇順で取得
	public List<Prefecture> findAllPrefectures() {

		return prefectureRepository.findAll(
				Sort.by(Sort.Direction.ASC, "prefectureId"));
	}

	// アレルギー品目一覧を取得
	public List<Allergen> findAllAllergens() {

		return allergenRepository
				.findAllByOrderByAllergenTypeAscAllergenIdAsc();
	}

}
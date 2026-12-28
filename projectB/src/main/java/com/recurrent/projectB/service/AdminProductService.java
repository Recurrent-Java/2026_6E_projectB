package com.recurrent.projectB.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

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

	// 投票数を取得するためのJdbcTemplate
	private final JdbcTemplate jdbcTemplate;

	// 商品画像の保存先
	public static final Path PRODUCT_IMAGE_DIRECTORY = Path.of(
			System.getProperty("user.home"),
			".47sweets",
			"uploads",
			"products");

	// 商品画像の最大容量（5MB）
	private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

	// 画像の最大幅・高さ
	private static final int MAX_DIMENSION = 4096;

	// 管理者用：全商品の一覧を取得
	public List<Product> findAllProducts() {

		return productRepository.findAll(
				Sort.by(Sort.Direction.ASC, "productId"));
	}

	// 管理者用：商品ごとの投票数を取得
	@Transactional(readOnly = true)
	public Map<Integer, Long> findVoteCounts() {

		String sql = """
				SELECT
				    p.product_id,
				    COUNT(v.vote_id) AS vote_count
				FROM products p
				LEFT JOIN votes v
				    ON p.product_id = v.product_id
				GROUP BY p.product_id
				""";

		return jdbcTemplate.query(sql, rs -> {

			Map<Integer, Long> voteCounts = new LinkedHashMap<>();

			while (rs.next()) {

				voteCounts.put(
						rs.getInt("product_id"),
						rs.getLong("vote_count"));
			}

			return voteCounts;
		});
	}

	// 管理者用：削除済み以外の商品をIDから取得
	public Product findProductById(Integer productId) {

		return productRepository.findById(productId)
				.filter(product -> !"削除済み".equals(
						product.getSalesStatus()))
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

		// 新しい商品を販売中として登録する場合
		if ("販売中".equals(product.getSalesStatus())) {

			// 同じ都道府県の販売中の商品を取得
			List<Product> oldProducts = productRepository
					.findByPrefecture_PrefectureIdAndSalesStatus(
							form.getPrefectureId(), "販売中");

			// 既存商品を販売停止に変更
			for (Product oldProduct : oldProducts) {

				oldProduct.setSalesStatus("販売停止");
			}

			// 既存商品の販売ステータスを保存
			productRepository.saveAll(oldProducts);
		}

		// 新しい商品を保存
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

		// 商品画像を保存
		String uploadedImageUrl = saveProductImage(form.getImageFile());

		// 新しい画像が選択された場合のみ変更
		if (uploadedImageUrl != null) {

			product.setImageUrl(uploadedImageUrl);
		}

		// 商品情報をセット
		product.setCategory(category);
		product.setPrefecture(prefecture);
		product.setName(form.getName());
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

	// 商品画像の保存処理
	private String saveProductImage(MultipartFile imageFile) {

		// 画像が選択されていない場合
		if (imageFile == null || imageFile.isEmpty()) {

			return null;
		}

		// ファイルサイズの確認
		if (imageFile.getSize() > MAX_FILE_SIZE) {

			throw new IllegalArgumentException(
					"商品画像は5MB以内で選択してください。");
		}

		try (
				InputStream input = imageFile.getInputStream();

				ImageInputStream imageInput = ImageIO.createImageInputStream(input)) {

			// 画像を読み込めない場合
			if (imageInput == null) {

				throw new IllegalArgumentException(
						"画像ファイルを読み込めませんでした。");
			}

			// 画像形式を確認
			Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);

			if (!readers.hasNext()) {

				throw new IllegalArgumentException(
						"JPEGまたはPNG形式の画像を選択してください。");
			}

			ImageReader reader = readers.next();

			try {

				// 画像情報を読み込む
				reader.setInput(imageInput, true, true);

				String format = reader.getFormatName();

				boolean isJpeg = "JPEG".equalsIgnoreCase(format);

				boolean isPng = "PNG".equalsIgnoreCase(format);

				// JPEG・PNG以外は保存しない
				if (!isJpeg && !isPng) {

					throw new IllegalArgumentException(
							"JPEGまたはPNG形式の画像を選択してください。");
				}

				// 画像サイズを取得
				int width = reader.getWidth(0);

				int height = reader.getHeight(0);

				// 画像サイズの確認
				if (width > MAX_DIMENSION
						|| height > MAX_DIMENSION
						|| width <= 0
						|| height <= 0) {

					throw new IllegalArgumentException(
							"画像の縦横は4096ピクセル以内にしてください。");
				}

				// 画像を読み込む
				BufferedImage image = reader.read(0);

				// 保存形式を設定
				String outputFormat = isJpeg ? "jpg" : "png";

				// 画像データを再生成
				ByteArrayOutputStream output = new ByteArrayOutputStream();

				if (!ImageIO.write(
						image, outputFormat, output)) {

					throw new IllegalArgumentException(
							"画像を保存できませんでした。");
				}

				// 重複しないファイル名を作成
				String fileName = UUID.randomUUID().toString()
						+ "." + outputFormat;

				// 保存先フォルダを作成
				Files.createDirectories(
						PRODUCT_IMAGE_DIRECTORY);

				// 画像の保存先
				Path savePath = PRODUCT_IMAGE_DIRECTORY.resolve(fileName);

				// 新しいファイルを作成
				Files.createFile(savePath);

				// 登録・更新失敗時の画像の後処理を設定
				TransactionSynchronizationManager
						.registerSynchronization(
								new TransactionSynchronization() {

									@Override
									public void afterCompletion(int status) {

										if (status == TransactionSynchronization.STATUS_ROLLED_BACK) {

											try {

												Files.deleteIfExists(savePath);

											} catch (IOException e) {

												System.getLogger(
														AdminProductService.class.getName())
														.log(
																System.Logger.Level.WARNING,
																"未登録画像の削除に失敗しました。",
																e);
											}
										}
									}
								});

				// 画像ファイルを保存
				Files.write(
						savePath,
						output.toByteArray());

				// DBに登録する画像URLを返す
				return "/product/image/" + fileName;

			} finally {

				// 画像読み込み処理を終了
				reader.dispose();
			}

		} catch (IOException e) {

			throw new IllegalArgumentException(
					"商品画像の保存に失敗しました。", e);
		}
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

			// アレルギーIDのチェック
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

		// 削除済み商品の編集を禁止
		if ("削除済み".equals(product.getSalesStatus())) {

			throw new IllegalArgumentException(
					"削除済みの商品は編集できません。");
		}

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

		// 削除済み商品の更新を禁止
		if ("削除済み".equals(product.getSalesStatus())) {

			throw new IllegalArgumentException(
					"削除済みの商品は更新できません。");
		}

		// 変更前の販売状況を取得
		String oldStatus = product.getSalesStatus();

		// 変更前の都道府県IDを取得
		Integer oldPrefectureId = product.getPrefecture().getPrefectureId();

		// Formの入力内容を既存のEntityにセット
		applyFormToProduct(form, product);

		// 変更後の都道府県IDを取得
		Integer newPrefectureId = product.getPrefecture().getPrefectureId();

		// 編集した商品を販売中にする場合
		if ("販売中".equals(product.getSalesStatus())) {

			// 同じ都道府県の販売中の商品を取得
			List<Product> activeProducts = productRepository
					.findByPrefecture_PrefectureIdAndSalesStatus(
							newPrefectureId, "販売中");

			// 編集対象の商品以外を販売停止にする
			for (Product activeProduct : activeProducts) {

				if (!productId.equals(activeProduct.getProductId())) {

					activeProduct.setSalesStatus("販売停止");
				}
			}

			// 既存商品の販売状況を保存
			productRepository.saveAll(activeProducts);
		}

		// 商品情報を更新
		Product updatedProduct = productRepository.save(product);

		// 販売中の商品を販売停止にした場合
		// または販売中の商品を別の都道府県に変更した場合
		if ("販売中".equals(oldStatus)
				&& ("販売停止".equals(product.getSalesStatus())
						|| !oldPrefectureId.equals(newPrefectureId))) {

			// 変更前の都道府県の販売中の商品を取得
			List<Product> activeProducts = productRepository
					.findByPrefecture_PrefectureIdAndSalesStatus(
							oldPrefectureId, "販売中");

			// 販売中の商品がなくなった場合
			if (activeProducts.isEmpty()) {

				// 同じ都道府県の販売停止中の商品を取得
				List<Product> oldProducts = productRepository
						.findByPrefecture_PrefectureIdAndSalesStatus(
								oldPrefectureId, "販売停止");

				// 編集対象より前に登録された商品のうち
				// 最も新しい商品を販売再開する
				oldProducts.stream()

						// 編集対象より前の商品に限定
						.filter(oldProduct -> oldProduct.getProductId() < productId)

						// 最も新しい商品を取得
						.max(Comparator.comparing(
								Product::getProductId))

						// 該当する商品が存在する場合
						.ifPresent(oldProduct -> {

							// 以前の商品を販売中に戻す
							oldProduct.setSalesStatus("販売中");

							// 販売状況を保存
							productRepository.save(oldProduct);
						});
			}
		}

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

		// 削除済み商品の販売ステータス変更を禁止
		if ("削除済み".equals(product.getSalesStatus())) {

			throw new IllegalArgumentException(
					"削除済みの商品は販売状況を変更できません。");
		}

		// 変更前の販売状況を取得
		String oldStatus = product.getSalesStatus();

		// 対象商品の都道府県IDを取得
		Integer prefectureId = product.getPrefecture().getPrefectureId();

		// 販売状況に変更がない場合
		if (salesStatus.equals(oldStatus)) {

			return product;
		}

		// 販売再開する場合
		if ("販売中".equals(salesStatus)) {

			// 同じ都道府県の販売中の商品を取得
			List<Product> activeProducts = productRepository
					.findByPrefecture_PrefectureIdAndSalesStatus(
							prefectureId, "販売中");

			// 対象商品以外を販売停止にする
			for (Product activeProduct : activeProducts) {

				if (!productId.equals(activeProduct.getProductId())) {

					activeProduct.setSalesStatus("販売停止");
				}
			}

			// 既存商品の販売状況を保存
			productRepository.saveAll(activeProducts);

			// 対象商品を販売中に変更
			product.setSalesStatus("販売中");

			// 販売再開した商品を保存して返す
			return productRepository.save(product);
		}

		// 販売停止する場合
		product.setSalesStatus("販売停止");

		// 販売停止を保存
		Product updatedProduct = productRepository.save(product);

		// 販売中の商品を停止した場合
		if ("販売中".equals(oldStatus)) {

			// 同じ都道府県の販売中の商品を取得
			List<Product> activeProducts = productRepository
					.findByPrefecture_PrefectureIdAndSalesStatus(
							prefectureId, "販売中");

			// 販売中の商品がなくなった場合
			if (activeProducts.isEmpty()) {

				// 同じ都道府県の販売停止中の商品を取得
				List<Product> oldProducts = productRepository
						.findByPrefecture_PrefectureIdAndSalesStatus(
								prefectureId, "販売停止");

				// 対象商品より前に登録された商品のうち
				// 最も新しい商品を取得して販売再開
				oldProducts.stream()

						// 対象商品より前の商品に限定
						.filter(oldProduct -> oldProduct.getProductId() < productId)

						// 最も新しい商品を取得
						.max(Comparator.comparing(
								Product::getProductId))

						// 該当する商品が存在する場合
						.ifPresent(oldProduct -> {

							// 以前の商品を販売中に戻す
							oldProduct.setSalesStatus("販売中");

							// 販売状況を保存
							productRepository.save(oldProduct);

						});
			}
		}

		// 更新対象の商品を返す
		return updatedProduct;
	}

	// 商品の論理削除
	@Transactional
	public void deleteProduct(Integer productId) {

		// 削除対象の商品を取得
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new IllegalArgumentException(
						"商品が存在しません。"));

		// すでに削除済みの場合
		if ("削除済み".equals(product.getSalesStatus())) {

			throw new IllegalArgumentException(
					"この商品はすでに削除されています。");
		}

		// 販売ステータスを削除済みに変更
		product.setSalesStatus("削除済み");

		// 商品情報を保存
		productRepository.save(product);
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
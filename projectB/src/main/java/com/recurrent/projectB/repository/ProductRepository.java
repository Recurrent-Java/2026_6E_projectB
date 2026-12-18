package com.recurrent.projectB.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.recurrent.projectB.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {

	// 販売中の商品一覧を取得
	List<Product> findBySalesStatus(String salesStatus);

	// 地方IDと販売ステータスから商品を検索
	List<Product> findByPrefecture_Region_RegionIdAndSalesStatus(
			Integer regionId, String salesStatus);

	// 都道府県IDと販売ステータスから商品を検索
	List<Product> findByPrefecture_PrefectureIdAndSalesStatus(
			Integer prefectureId, String salesStatus);

	// カテゴリIDと販売ステータスから商品を検索
	List<Product> findByCategory_CategoryIdAndSalesStatus(
			Integer categoryId, String salesStatus);

	// 商品名から部分一致で商品を検索
	List<Product> findByNameContainingAndSalesStatus(
			String name, String salesStatus);

	// 販売中のおすすめ商品を取得
	List<Product> findByIsRecommendedTrueAndSalesStatus(
			String salesStatus);

	// 販売中の新着商品を3件取得
	List<Product> findTop3BySalesStatusOrderByCreatedAtDescProductIdDesc(
			String salesStatus);

	// 指定したアレルギー品目を含まない販売中の商品を取得
	@Query("""
			SELECT p
			FROM Product p
			WHERE p.salesStatus = '販売中'
			AND p.allergyStatus = '確認済み'
			AND NOT EXISTS (
			    SELECT pa
			    FROM ProductAllergen pa
			    WHERE pa.product = p
			    AND pa.allergen.allergenId IN :allergenIds
			)
			""")
	List<Product> findProductsExcludingAllergens(
			@Param("allergenIds") List<Integer> allergenIds);

	// 複数のカテゴリIDと販売ステータスから商品を検索
	List<Product> findByCategory_CategoryIdInAndSalesStatus(
			List<Integer> categoryIds, String salesStatus);

	// カテゴリ別の販売中の商品件数を取得
	long countByCategory_CategoryIdAndSalesStatus(
			Integer categoryId, String salesStatus);

}
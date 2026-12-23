package com.recurrent.projectB.shop.controller;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.recurrent.projectB.entity.Allergen;
import com.recurrent.projectB.entity.Category;
import com.recurrent.projectB.entity.Prefecture;
import com.recurrent.projectB.entity.Product;
import com.recurrent.projectB.entity.ProductAllergen;
import com.recurrent.projectB.entity.Region;
import com.recurrent.projectB.service.AdminProductService;
import com.recurrent.projectB.service.ProductService;
import com.recurrent.projectB.service.VoteService;
import com.recurrent.projectB.shop.form.ProductSearchForm;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final VoteService voteService;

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

    // 共通：地方一覧を取得（絞り込みの「地域」で使う）
    @ModelAttribute("regions")
    public List<Region> getRegions() {
        return productService.findAllRegions();
    }

    // 共通：NEW表示用の商品ID一覧を取得
    @ModelAttribute("newProductIds")
    public List<Integer> getNewProductIds() {
        return productService.findNewProductIds();
    }

    // 商品一覧・キーワード検索・複数条件での絞り込み
    // 画面（shop/product/list.html）の入力欄の値は ProductSearchForm で受け取る
    //   keyword … キーワード
    //   mode    … and：すべて含む／or：いずれかを含む
    //   cat     … カテゴリID（複数）
    //   alg     … 除外するアレルゲンのコード（複数）
    //   region  … 地方ID
    //   pref    … 都道府県ID
    //   pick    … rec：おすすめだけ
    //   sort    … rec：おすすめ順／new：新着順／vote：人気順／low：価格の安い順／high：価格の高い順
    @GetMapping({ "", "/search" })
    public String showProductList(
            @ModelAttribute("searchForm") ProductSearchForm form,
            Model model) {

        // 画面の値を検索メソッドの引数に変換
        String keyword = form.getKeyword();
        boolean matchAll = !"or".equals(form.getMode());
        List<Integer> categoryIds = form.getCat().isEmpty() ? null : form.getCat();
        List<Integer> allergenIds = toAllergenIds(form.getAlg());
        Integer regionId = form.getRegion();
        boolean recommendedOnly = "rec".equals(form.getPick());

        // 複数条件を組み合わせた商品検索
        List<Product> products = productService.searchProductsByConditions(
                keyword, matchAll, categoryIds, allergenIds, regionId, recommendedOnly);

        // 都道府県で絞り込み
        if (form.getPref() != null) {
            Prefecture prefecture = productService.findPrefectureById(form.getPref());
            if (prefecture == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "都道府県が見つかりません。");
            }
            products = products.stream()
                    .filter(p -> form.getPref().equals(p.getPrefecture().getPrefectureId()))
                    .toList();
            model.addAttribute("prefecture", prefecture);
        }

        // 検索結果の並び替え
        products = productService.sortProducts(products, toSortKey(form.getSort()));

        // アレルギー情報未確認商品の除外件数を取得
        long unknownCount = productService.countExcludedUnknownAllergyProducts(
                keyword, matchAll, categoryIds, allergenIds, regionId, recommendedOnly);

        // 画面に渡す
        model.addAttribute("products", products);
        model.addAttribute("unknownCount", unknownCount);

        return "shop/product/list";
    }

    // カテゴリ別の商品一覧画面
    @GetMapping("/category/{categoryId}")
    public String showProductsByCategory(
            @PathVariable("categoryId") Integer categoryId,
            @ModelAttribute("searchForm") ProductSearchForm form,
            Model model) {

        form.setCat(new ArrayList<>(List.of(categoryId)));
        return showProductList(form, model);
    }

    // 都道府県別の商品一覧画面
    @GetMapping("/prefecture/{prefectureId}")
    public String showProductsByPrefecture(
            @PathVariable("prefectureId") Integer prefectureId,
            @ModelAttribute("searchForm") ProductSearchForm form,
            Model model) {

        form.setPref(prefectureId);
        return showProductList(form, model);
    }

    // おすすめ商品の一覧画面
    @GetMapping("/recommended")
    public String showRecommendedProducts(
            @ModelAttribute("searchForm") ProductSearchForm form,
            Model model) {

        form.setPick("rec");
        return showProductList(form, model);
    }

    // アレルギー除外検索（アレルゲンIDで受け取る）
    @GetMapping("/allergy")
    public String searchByAllergy(
            @RequestParam(name = "allergenIds", required = false) List<Integer> allergenIds,
            @ModelAttribute("searchForm") ProductSearchForm form,
            Model model) {

        if (allergenIds != null) {
            form.setAlg(new ArrayList<>(productService.findAllAllergens().stream()
                    .filter(a -> allergenIds.contains(a.getAllergenId()))
                    .map(Allergen::getCode)
                    .toList()));
        }
        return showProductList(form, model);
    }

    // アップロードされた商品画像を表示
    @GetMapping("/image/{fileName}")
    public ResponseEntity<Resource> showProductImage(

            @PathVariable("fileName") String fileName) {

        // ファイル名の形式を確認
        if (!fileName.matches(
                "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png)")) {

            return ResponseEntity.notFound().build();
        }

        // 商品画像の保存先を取得
        Path imagePath = AdminProductService.PRODUCT_IMAGE_DIRECTORY
                .resolve(fileName)
                .normalize();

        // 画像ファイルの存在確認
        if (!Files.isRegularFile(
                imagePath, LinkOption.NOFOLLOW_LINKS)
                || !Files.isReadable(imagePath)) {

            return ResponseEntity.notFound().build();
        }

        // 画像ファイルを取得
        Resource resource = new FileSystemResource(imagePath);

        // 画像形式を設定
        MediaType mediaType = fileName.endsWith(".png")
                ? MediaType.IMAGE_PNG
                : MediaType.IMAGE_JPEG;

        // 画像をブラウザに返す
        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(resource);
    }

    // 商品詳細画面
    @GetMapping("/{productId}")
    public String showProductDetail(
            @PathVariable("productId") Integer productId,
            @RequestHeader(value = "Referer", required = false) String referer,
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
        // 人気投票ランキングの順位・得票数（ランキング対象外の商品は入れない）
        voteService.findRankingByProductId(productId)
                .ifPresent(r -> {
                    model.addAttribute("ranking", r.getRankNo());
                    model.addAttribute("voteCount", r.getVoteCount());
                });

        // パンくずの種類（どの画面から来たか）
        model.addAttribute("from", detectFrom(referer));

        return "shop/product/detail";
    }

    // 前の画面のURL → パンくずの種類
    //   category … スイーツの種類から探す（商品一覧・カテゴリ別の一覧・チェックボックスでの絞り込み）から来た
    //   ranking  … ご当地スイーツ人気投票ランキングから来た
    //   region   … それ以外（地域から・都道府県別の一覧・トップ・関連商品・URL直接入力など）
    private String detectFrom(String referer) {
        if (referer == null) {
            return "region";
        }
        if (referer.contains("/product/category/")) {
            return "category";
        }
        if (referer.contains("/ranking")) {
            return "ranking";
        }

        // 商品一覧（/product・/product/search・/product/recommended・/product/allergy）から来た場合
        // チェックボックスで絞り込むと /product?cat=2 のようなURLになるため、ここで判定する
        // ただし、都道府県で絞り込んだ一覧（pref=13 など）は「地域から探す」の続きなので region のまま
        try {
            URI uri = URI.create(referer);
            String path = uri.getPath();
            String query = uri.getQuery();

            boolean fromList = path != null
                    && (path.endsWith("/product")
                            || path.endsWith("/product/search")
                            || path.endsWith("/product/recommended")
                            || path.endsWith("/product/allergy"));
            // 絞り込み欄には pref の隠し項目があり、空のまま「pref=」で送られることがあるため、値が入っているときだけ都道府県とみなす
            boolean byPrefecture = query != null
                    && query.matches("(.*&)?pref=[^&]+.*");

            if (fromList && !byPrefecture) {
                return "category";
            }
        } catch (IllegalArgumentException e) {
            // URLの形式が正しくない場合は region のまま
        }

        return "region";
    }

    // アレルゲンのコード（egg など）→ アレルゲンIDに変換
    private List<Integer> toAllergenIds(List<String> codes) {
        if (codes == null || codes.isEmpty()) {
            return null;
        }
        return productService.findAllAllergens().stream()
                .filter(a -> codes.contains(a.getCode()))
                .map(Allergen::getAllergenId)
                .toList();
    }

    // 画面の並び順の値 → sortProducts の値に変換
    private String toSortKey(String sort) {
        if (sort == null) {
            return "recommended";
        }
        return switch (sort) {
            case "new" -> "newest";
            case "low" -> "priceAsc";
            case "high" -> "priceDesc";
            // vote（人気（投票数）順）は sortProducts に未実装のため、おすすめ順で表示
            default -> "recommended";
        };
    }
}
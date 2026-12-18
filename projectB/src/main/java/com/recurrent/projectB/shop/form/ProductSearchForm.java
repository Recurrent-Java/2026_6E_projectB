package com.recurrent.projectB.shop.form;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

/**
 * 商品一覧（種類から探す・検索・都道府県別）の絞り込み条件
 * 画面（shop/product/list.html）の入力欄の name と同じ名前にしている
 *
 *   /product?keyword=いちご 抹茶&mode=or&cat=1&cat=3&alg=egg&region=2&pref=13&pick=rec&sort=new
 */
@Data
public class ProductSearchForm {

    /** キーワード（全角・半角スペース区切りで複数） */
    private String keyword = "";

    /** 複数キーワードの扱い（and：すべて含む／or：いずれかを含む） */
    private String mode = "and";

    /** カテゴリID（複数選択） */
    private List<Integer> cat = new ArrayList<>();

    /** 除外するアレルゲンのコード（allergens.code、複数選択） */
    private List<String> alg = new ArrayList<>();

    /** 地方ID */
    private Integer region;

    /** 都道府県ID */
    private Integer pref;

    /** rec：おすすめだけ */
    private String pick = "";

    /** 並び順（rec：おすすめ順／new：新着順／vote：人気（投票数）順／low：価格の安い順／high：価格の高い順） */
    private String sort = "rec";
}
package com.recurrent.projectB.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectB.entity.Allergen;

public interface AllergenRepository extends JpaRepository<Allergen, Integer> {

    // アレルギー品目一覧を区分・IDの昇順で取得
    List<Allergen> findAllByOrderByAllergenTypeAscAllergenIdAsc();

    // 特定原材料区分からアレルギー品目を取得
    List<Allergen> findByAllergenTypeOrderByAllergenIdAsc(
            Integer allergenType);

}
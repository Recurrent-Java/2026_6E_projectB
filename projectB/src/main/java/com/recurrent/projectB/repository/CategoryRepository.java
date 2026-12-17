package com.recurrent.projectB.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectB.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {

    // カテゴリ一覧をカテゴリIDの昇順で取得
    List<Category> findAllByOrderByCategoryIdAsc();

}
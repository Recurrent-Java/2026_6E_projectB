package com.recurrent.projectB.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectB.entity.Prefecture;

public interface PrefectureRepository extends JpaRepository<Prefecture, Integer> {

    // 地方IDから都道府県一覧を取得
    List<Prefecture> findByRegion_RegionIdOrderByPrefectureIdAsc(
            Integer regionId);

}
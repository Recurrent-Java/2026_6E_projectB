package com.recurrent.projectB.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectB.entity.Region;

public interface RegionRepository extends JpaRepository<Region, Integer> {

    // 地方一覧を地方IDの昇順で取得
    List<Region> findAllByOrderByRegionIdAsc();

}
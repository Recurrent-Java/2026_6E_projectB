package com.recurrent.projectB.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.recurrent.projectB.entity.Prefectures;

@Repository
public interface PrefecturesRepository extends JpaRepository<Prefectures, Integer> {
	
	// 地方IDを指定して都道府県を取得する
	List<Prefectures> findByRegion_RegionId(Integer regionId);

}

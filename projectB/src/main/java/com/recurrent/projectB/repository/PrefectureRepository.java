package com.recurrent.projectB.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.recurrent.projectB.entity.Prefecture;

@Repository
public interface PrefectureRepository extends JpaRepository<Prefecture, Integer> {
	
	// 地方IDを指定して都道府県を取得する
	List<Prefecture> findByRegion_RegionId(Integer regionId);

}

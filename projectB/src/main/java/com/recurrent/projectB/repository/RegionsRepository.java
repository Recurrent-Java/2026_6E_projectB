package com.recurrent.projectB.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.recurrent.projectB.entity.Regions;

@Repository
public interface RegionsRepository extends JpaRepository<Regions, Integer> {

}

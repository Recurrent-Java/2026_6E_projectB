package com.recurrent.projectB.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.recurrent.projectB.entity.Allergen;

@Repository
public interface AllergenRepository extends JpaRepository<Allergen, Integer> {

}

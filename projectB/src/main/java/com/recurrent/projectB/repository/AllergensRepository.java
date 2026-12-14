package com.recurrent.projectB.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.recurrent.projectB.entity.Allergens;

@Repository
public interface AllergensRepository extends JpaRepository<Allergens, Integer> {

}

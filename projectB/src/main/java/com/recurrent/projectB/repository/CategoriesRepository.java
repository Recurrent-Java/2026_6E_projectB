package com.recurrent.projectB.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.recurrent.projectB.entity.Categories;

@Repository
public interface CategoriesRepository extends JpaRepository<Categories, Integer> {

}

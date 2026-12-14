package com.recurrent.projectB.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectB.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {

}
package com.recurrent.projectB.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "allergens")
@Getter
@Setter
public class Allergens {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "allergen_id")
	private Integer allergenId;
	
	@Column(name = "name", nullable = false, length =50)
	private String name;
	
	@Column(name = "code", nullable = false, length = 50, unique =true)
	private String code;

}

package com.recurrent.projectB.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "prefectures")
@Getter
@Setter
public class Prefectures {

	@Id
	@Column(name = "prefecture_id")
	private Integer prefectureId;
	
	@ManyToOne
	@JoinColumn(name = "region_id", nullable = false)
	private Regions region;
	
	@Column(name = "name", nullable = false, length = 20)
	private String name;
	
}

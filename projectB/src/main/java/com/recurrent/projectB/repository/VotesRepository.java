package com.recurrent.projectB.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectB.entity.Votes;

public interface VotesRepository extends JpaRepository<Votes, Integer> {

}

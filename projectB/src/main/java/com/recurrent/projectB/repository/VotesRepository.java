package com.recurrent.projectB.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectB.entity.Vote;

public interface VoteRepository extends JpaRepository<Vote, Integer> {

}

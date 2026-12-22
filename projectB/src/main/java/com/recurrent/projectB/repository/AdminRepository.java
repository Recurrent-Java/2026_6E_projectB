package com.recurrent.projectB.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.recurrent.projectB.entity.Admin;

public interface AdminRepository
        extends JpaRepository<Admin, Integer> {

    Optional<Admin> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndAdminIdNot(
            String username, Integer adminId);

    /**
     * 管理者情報をID順に取得し、排他ロックをかける
     * 管理者の登録・編集・削除時の競合を防止する
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Admin a ORDER BY a.adminId ASC")
    List<Admin> findAllForUpdate();
}
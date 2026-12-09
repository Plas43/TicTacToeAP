package com.ttt.datasource.repository;

import com.ttt.datasource.model.MyUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<MyUser, UUID> {

    @Query("SELECT u FROM MyUser u WHERE u.login = :login")
    Optional<MyUser> findByLogin(@Param("login") String login);

    boolean existsByLogin(String login);
}
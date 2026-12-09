package com.ttt.datasource.repository;

import com.ttt.datasource.model.GameEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameRepositoryPostgre extends JpaRepository<GameEntity,String> {

}

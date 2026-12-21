package com.ttt.datasource.repository;

import com.ttt.datasource.model.GameEntity;
import com.ttt.datasource.model.PlayerRating;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GameRepositoryPostgre extends JpaRepository<GameEntity,String> {

    @Query("""
            SELECT g FROM GameEntity g
            WHERE (g.status = 'VICTORY_PLAYER1' OR g.status = 'VICTORY_PLAYER2' OR g.status = 'DRAW')
              AND (g.player1.uuid = :uuid OR g.player2.uuid = :uuid)
            """)
    List<GameEntity> findFinishedGamesByUserUuid(@Param("uuid") UUID uuid);

    @Query("""
    SELECT new com.ttt.datasource.model.PlayerRating(
        u.id,
        CAST(SUM(CASE WHEN (g.player1 = u AND g.status = 'VICTORY_PLAYER1')
                        OR (g.player2 = u AND g.status = 'VICTORY_PLAYER2') THEN 1 ELSE 0 END) AS double)
        /
        NULLIF(CAST(SUM(CASE WHEN (g.player1 = u AND g.status = 'VICTORY_PLAYER1')
                              OR (g.player2 = u AND g.status = 'VICTORY_PLAYER2')
                              OR g.status = 'DRAW' THEN 1 ELSE 0 END) AS double), 0)
    )
    FROM MyUser u
    LEFT JOIN GameEntity g
        ON g.player1 = u OR g.player2 = u
    GROUP BY u.id
    ORDER BY 2 DESC
    """)
    List<PlayerRating> getTopPlayers(Pageable pageable);
}

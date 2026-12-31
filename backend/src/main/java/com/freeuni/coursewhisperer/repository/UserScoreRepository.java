package com.freeuni.coursewhisperer.repository;

import com.freeuni.coursewhisperer.data.entity.UserScoreEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserScoreRepository extends AbstractRepository<UserScoreEntity, Long> {
    UserScoreEntity findByUsername(String username);

    List<UserScoreEntity> findAllByOrderByScoreDescUsernameAsc();

    /** The database does the adding, so no vote is lost when several arrive at the same time. */
    @Modifying(flushAutomatically = true)
    @Query("update UserScoreEntity s set s.score = s.score + :change where s.username = :username")
    void addToScore(String username, int change);

    void deleteByUsername(String username);
}

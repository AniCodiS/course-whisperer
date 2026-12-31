package com.freeuni.coursewhisperer.repository;

import com.freeuni.coursewhisperer.data.entity.StudyGroupEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudyGroupRepository extends AbstractRepository<StudyGroupEntity, Long> {
    StudyGroupEntity findByGroupName(String name);

    /** SELECT ... FOR UPDATE: whoever changes the members waits for the others, so the count stays right. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from StudyGroupEntity g where g.groupName = :name")
    StudyGroupEntity findByGroupNameForUpdate(String name);

    List<StudyGroupEntity> findBySubjectName(String name);

    boolean existsByGroupName(String name);
}

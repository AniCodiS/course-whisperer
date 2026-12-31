package com.freeuni.coursewhisperer.repository;

import com.freeuni.coursewhisperer.data.entity.PassedSubjectEntity;
import com.freeuni.coursewhisperer.data.enums.EGrade;

import java.util.List;

public interface PassedSubjectRepository extends AbstractRepository<PassedSubjectEntity, Long> {
    List<PassedSubjectEntity> findByUsernameAndGradeNot(String username, EGrade grade);

    List<PassedSubjectEntity> findByUsernameOrderByGradeScoreAsc(String username);

    boolean existsByUsernameAndSubject(String username, String subject);

    void deleteByUsername(String username);
}

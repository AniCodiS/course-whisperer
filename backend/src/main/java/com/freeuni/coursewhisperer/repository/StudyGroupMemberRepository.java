package com.freeuni.coursewhisperer.repository;

import com.freeuni.coursewhisperer.data.entity.StudyGroupMemberEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudyGroupMemberRepository extends AbstractRepository<StudyGroupMemberEntity, Long> {
    StudyGroupMemberEntity findByStudyGroupGroupNameAndMemberUsername(String groupName, String username);

    List<StudyGroupMemberEntity> findByMemberUsernameOrderByStudyGroupId(String username);

    void deleteByStudyGroupGroupName(String groupName);
}

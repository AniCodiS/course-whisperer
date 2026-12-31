package com.freeuni.coursewhisperer.service;

import com.freeuni.coursewhisperer.data.api.dto.StudyGroupMemberResponse;
import com.freeuni.coursewhisperer.data.entity.StudyGroupEntity;
import com.freeuni.coursewhisperer.data.entity.StudyGroupMemberEntity;
import com.freeuni.coursewhisperer.data.entity.UserEntity;
import com.freeuni.coursewhisperer.exception.ExceptionFactory;
import com.freeuni.coursewhisperer.repository.StudyGroupMemberRepository;
import com.freeuni.coursewhisperer.repository.StudyGroupRepository;
import com.freeuni.coursewhisperer.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudyGroupMemberService {

    private final StudyGroupMemberRepository studyGroupMemberRepository;
    private final StudyGroupRepository studyGroupRepository;
    private final UserRepository userRepository;

    public StudyGroupMemberService(StudyGroupMemberRepository studyGroupMemberRepository,
                                   StudyGroupRepository studyGroupRepository,
                                   UserRepository userRepository) {
        this.studyGroupMemberRepository = studyGroupMemberRepository;
        this.studyGroupRepository = studyGroupRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<StudyGroupMemberResponse> getAllStudyGroupMembers() {
        return studyGroupMemberRepository.findAll().stream()
                .map(member -> new StudyGroupMemberResponse(
                        member.getStudyGroup().getGroupName(), member.getMember().getUsername()))
                .toList();
    }

    @Transactional
    public StudyGroupMemberResponse joinGroup(String username, String groupName) {
        UserEntity user = userRepository.findByUsername(username);
        if (user == null) {
            throw ExceptionFactory.UserNotFound();
        }
        StudyGroupEntity studyGroup = studyGroupRepository.findByGroupNameForUpdate(groupName);
        if (studyGroup == null) {
            throw ExceptionFactory.StudyGroupNotFound();
        }
        if (studyGroupMemberRepository.findByStudyGroupGroupNameAndMemberUsername(groupName, username) != null) {
            throw ExceptionFactory.StudyGroupMemberAlreadyExists();
        }
        if (studyGroup.getCurrentMemberCount() >= studyGroup.getMaxMemberCount()) {
            throw ExceptionFactory.StudyGroupIsFull();
        }
        studyGroup.setCurrentMemberCount(studyGroup.getCurrentMemberCount() + 1);
        studyGroupMemberRepository.save(new StudyGroupMemberEntity(studyGroup, user));
        return new StudyGroupMemberResponse(groupName, username);
    }

    @Transactional
    public void leaveGroup(String username, String groupName) {
        StudyGroupEntity studyGroup = studyGroupRepository.findByGroupNameForUpdate(groupName);
        StudyGroupMemberEntity member =
                studyGroupMemberRepository.findByStudyGroupGroupNameAndMemberUsername(groupName, username);
        if (studyGroup == null || member == null) {
            throw ExceptionFactory.StudyGroupMemberNotFound();
        }
        studyGroup.setCurrentMemberCount(studyGroup.getCurrentMemberCount() - 1);
        studyGroupMemberRepository.delete(member);
    }

    @Transactional
    public void leaveAllGroups(String username) {
        studyGroupMemberRepository.findByMemberUsernameOrderByStudyGroupId(username).stream()
                .map(member -> member.getStudyGroup().getGroupName())
                .toList()
                .forEach(groupName -> leaveGroup(username, groupName));
    }
}

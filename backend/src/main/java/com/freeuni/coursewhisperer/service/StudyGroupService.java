package com.freeuni.coursewhisperer.service;

import com.freeuni.coursewhisperer.data.api.dto.StudyGroupDTO;
import com.freeuni.coursewhisperer.data.api.dto.StudyGroupResponse;
import com.freeuni.coursewhisperer.data.entity.StudyGroupEntity;
import com.freeuni.coursewhisperer.data.mapper.StudyGroupResponseMapper;
import com.freeuni.coursewhisperer.exception.ExceptionFactory;
import com.freeuni.coursewhisperer.repository.StudyGroupMemberRepository;
import com.freeuni.coursewhisperer.repository.StudyGroupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudyGroupService {

    private static final int MAX_MEMBERS = 10;

    private final StudyGroupRepository studyGroupRepository;
    private final StudyGroupMemberRepository studyGroupMemberRepository;
    private final StudyGroupResponseMapper mapper;

    public StudyGroupService(StudyGroupRepository studyGroupRepository,
                             StudyGroupMemberRepository studyGroupMemberRepository,
                             StudyGroupResponseMapper mapper) {
        this.studyGroupRepository = studyGroupRepository;
        this.studyGroupMemberRepository = studyGroupMemberRepository;
        this.mapper = mapper;
    }

    public List<StudyGroupResponse> getAllStudyGroups() {
        return studyGroupRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    public List<StudyGroupResponse> filterStudyGroupsBySubject(String subjectName) {
        return studyGroupRepository.findBySubjectName(subjectName).stream().map(mapper::toResponse).toList();
    }

    public StudyGroupResponse getStudyGroupByGroupName(String groupName) {
        StudyGroupEntity studyGroup = studyGroupRepository.findByGroupName(groupName);
        if (studyGroup == null) {
            throw ExceptionFactory.StudyGroupNotFound();
        }
        return mapper.toResponse(studyGroup);
    }

    @Transactional
    public StudyGroupResponse createStudyGroup(String username, StudyGroupDTO dto) {
        checkNameIsFree(dto.getGroupName());
        return mapper.toResponse(studyGroupRepository.save(new StudyGroupEntity(
                dto.getSubjectName(), username, dto.getMeetingTime(), dto.getGroupName(), 0, MAX_MEMBERS)));
    }

    @Transactional
    public StudyGroupResponse updateStudyGroup(String username, String groupName, StudyGroupDTO dto) {
        StudyGroupEntity studyGroup = findOwnGroup(username, groupName);
        if (!groupName.equals(dto.getGroupName())) {
            checkNameIsFree(dto.getGroupName());
        }
        studyGroup.setGroupName(dto.getGroupName());
        studyGroup.setSubjectName(dto.getSubjectName());
        studyGroup.setMeetingTime(dto.getMeetingTime());
        return mapper.toResponse(studyGroup);
    }

    @Transactional
    public void deleteStudyGroup(String username, String groupName) {
        StudyGroupEntity studyGroup = findOwnGroup(username, groupName);
        studyGroupMemberRepository.deleteByStudyGroupGroupName(groupName);
        studyGroupRepository.delete(studyGroup);
    }

    private StudyGroupEntity findOwnGroup(String username, String groupName) {
        StudyGroupEntity studyGroup = studyGroupRepository.findByGroupNameForUpdate(groupName);
        if (studyGroup == null) {
            throw ExceptionFactory.StudyGroupNotFound();
        }
        if (!studyGroup.getCreatorUsername().equals(username)) {
            throw ExceptionFactory.StudyGroupNotYours();
        }
        return studyGroup;
    }

    private void checkNameIsFree(String groupName) {
        if (studyGroupRepository.existsByGroupName(groupName)) {
            throw ExceptionFactory.StudyGroupAlreadyExists();
        }
    }
}

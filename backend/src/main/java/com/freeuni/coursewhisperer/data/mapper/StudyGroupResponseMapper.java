package com.freeuni.coursewhisperer.data.mapper;

import com.freeuni.coursewhisperer.data.api.dto.StudyGroupResponse;
import com.freeuni.coursewhisperer.data.entity.StudyGroupEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface StudyGroupResponseMapper {
    StudyGroupResponse toResponse(StudyGroupEntity studyGroup);
}

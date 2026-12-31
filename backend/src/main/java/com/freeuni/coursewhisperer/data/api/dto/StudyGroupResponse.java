package com.freeuni.coursewhisperer.data.api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class StudyGroupResponse {
    private String groupName;
    private String subjectName;
    private LocalDateTime meetingTime;
    private String creatorUsername;
    private Integer currentMemberCount;
    private Integer maxMemberCount;
}

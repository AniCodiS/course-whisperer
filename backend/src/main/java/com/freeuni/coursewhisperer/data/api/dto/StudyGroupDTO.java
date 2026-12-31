package com.freeuni.coursewhisperer.data.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class StudyGroupDTO {
    @NotBlank
    private String groupName;
    private String subjectName;
    private LocalDateTime meetingTime;
}

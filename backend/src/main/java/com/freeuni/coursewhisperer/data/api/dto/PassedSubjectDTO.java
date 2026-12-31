package com.freeuni.coursewhisperer.data.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PassedSubjectDTO {
    private Long id;
    private String username;
    @NotBlank
    private String subject;
    private String subjectName;
    private String grade;
    @NotNull
    @Min(0)
    @Max(100)
    private Integer gradeScore;
}

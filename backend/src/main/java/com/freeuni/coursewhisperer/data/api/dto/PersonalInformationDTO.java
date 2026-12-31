package com.freeuni.coursewhisperer.data.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class PersonalInformationDTO {
    @NotBlank
    private String firstName;
    @NotBlank
    private String lastName;
    private Integer year;
    private String faculty;
}

package com.freeuni.coursewhisperer.controller;

import com.freeuni.coursewhisperer.data.api.dto.StudyGroupDTO;
import com.freeuni.coursewhisperer.data.api.dto.StudyGroupResponse;
import com.freeuni.coursewhisperer.service.StudyGroupService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/study-group")
public class StudyGroupController {

    private final StudyGroupService studyGroupService;

    public StudyGroupController(StudyGroupService studyGroupService) {
        this.studyGroupService = studyGroupService;
    }

    @GetMapping("/all")
    public List<StudyGroupResponse> getAllStudyGroups() {
        return studyGroupService.getAllStudyGroups();
    }

    @GetMapping("/filter")
    public List<StudyGroupResponse> filterStudyGroupsBySubject(@RequestParam String subjectName) {
        return studyGroupService.filterStudyGroupsBySubject(subjectName);
    }

    @GetMapping("/get/{groupName}")
    public StudyGroupResponse getStudyGroup(@PathVariable String groupName) {
        return studyGroupService.getStudyGroupByGroupName(groupName);
    }

    @PostMapping("/create")
    public StudyGroupResponse createStudyGroup(Principal principal, @RequestBody @Valid StudyGroupDTO studyGroupDTO) {
        return studyGroupService.createStudyGroup(principal.getName(), studyGroupDTO);
    }

    @PutMapping("/update/{groupName}")
    public StudyGroupResponse updateStudyGroup(Principal principal, @PathVariable String groupName,
                                               @RequestBody @Valid StudyGroupDTO studyGroupDTO) {
        return studyGroupService.updateStudyGroup(principal.getName(), groupName, studyGroupDTO);
    }

    @DeleteMapping("/delete/{groupName}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudyGroup(Principal principal, @PathVariable String groupName) {
        studyGroupService.deleteStudyGroup(principal.getName(), groupName);
    }
}

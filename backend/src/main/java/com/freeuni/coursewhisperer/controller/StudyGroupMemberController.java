package com.freeuni.coursewhisperer.controller;

import com.freeuni.coursewhisperer.data.api.dto.StudyGroupMemberDTO;
import com.freeuni.coursewhisperer.data.api.dto.StudyGroupMemberResponse;
import com.freeuni.coursewhisperer.service.StudyGroupMemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/study-group-member")
public class StudyGroupMemberController {

    private final StudyGroupMemberService studyGroupMemberService;

    public StudyGroupMemberController(StudyGroupMemberService studyGroupMemberService) {
        this.studyGroupMemberService = studyGroupMemberService;
    }

    @GetMapping("/all")
    public List<StudyGroupMemberResponse> getAllStudyGroupMembers() {
        return studyGroupMemberService.getAllStudyGroupMembers();
    }

    @PostMapping("/join")
    public StudyGroupMemberResponse join(Principal principal, @RequestBody @Valid StudyGroupMemberDTO dto) {
        return studyGroupMemberService.joinGroup(principal.getName(), dto.getGroupName());
    }

    @PostMapping("/leave")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leave(Principal principal, @RequestBody @Valid StudyGroupMemberDTO dto) {
        studyGroupMemberService.leaveGroup(principal.getName(), dto.getGroupName());
    }
}

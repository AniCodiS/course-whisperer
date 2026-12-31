package com.freeuni.coursewhisperer.controller;

import com.freeuni.coursewhisperer.data.api.dto.PassedSubjectDTO;
import com.freeuni.coursewhisperer.data.mapper.PassedSubjectMapper;
import com.freeuni.coursewhisperer.service.PassedSubjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/passedSubject")
public class PassedSubjectController {

    private final PassedSubjectService passedSubjectService;
    private final PassedSubjectMapper mapper;

    public PassedSubjectController(PassedSubjectService passedSubjectService, PassedSubjectMapper mapper) {
        this.passedSubjectService = passedSubjectService;
        this.mapper = mapper;
    }

    @PostMapping("/create-subject")
    public PassedSubjectDTO create(Principal principal, @RequestBody @Valid PassedSubjectDTO dto) {
        return mapper.modelToDto(passedSubjectService.createPassedSubject(
                principal.getName(), dto.getSubject(), dto.getGradeScore()));
    }

    @GetMapping("/retrieve-subjects")
    public List<PassedSubjectDTO> getMine(Principal principal) {
        return passedSubjectService.getGradedSubjects(principal.getName()).stream().map(mapper::modelToDto).toList();
    }

    @PutMapping("/{id}")
    public PassedSubjectDTO update(Principal principal, @PathVariable Long id, @RequestBody @Valid PassedSubjectDTO dto) {
        return mapper.modelToDto(passedSubjectService.updateGrade(principal.getName(), id, dto.getGradeScore()));
    }

    @DeleteMapping("/remove/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Principal principal, @PathVariable Long id) {
        passedSubjectService.deletePassedSubject(principal.getName(), id);
    }
}

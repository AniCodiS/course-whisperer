package com.freeuni.coursewhisperer.controller;

import com.freeuni.coursewhisperer.data.api.dto.PersonalInformationDTO;
import com.freeuni.coursewhisperer.data.api.dto.PersonalInformationResponse;
import com.freeuni.coursewhisperer.data.api.dto.UpdatePersonalInformationDTO;
import com.freeuni.coursewhisperer.service.PersonalInformationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/personal-information")
public class PersonalInformationController {

    private final PersonalInformationService personalInformationService;

    public PersonalInformationController(PersonalInformationService personalInformationService) {
        this.personalInformationService = personalInformationService;
    }

    @GetMapping("/all")
    public List<PersonalInformationResponse> getAllPersonalInformation() {
        return personalInformationService.getAllPersonalInformation();
    }

    @GetMapping("/me")
    public PersonalInformationResponse getMine(Principal principal) {
        return personalInformationService.getPersonalInformation(principal.getName());
    }

    @PostMapping("/me")
    public PersonalInformationResponse createMine(Principal principal, @RequestBody @Valid PersonalInformationDTO dto) {
        return personalInformationService.createPersonalInformation(principal.getName(), dto);
    }

    @PutMapping("/me")
    public PersonalInformationResponse updateMine(Principal principal, @RequestBody UpdatePersonalInformationDTO dto) {
        return personalInformationService.updatePersonalInformation(principal.getName(), dto);
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMine(Principal principal) {
        personalInformationService.deletePersonalInformation(principal.getName());
    }
}

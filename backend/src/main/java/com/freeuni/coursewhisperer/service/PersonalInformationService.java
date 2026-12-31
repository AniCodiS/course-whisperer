package com.freeuni.coursewhisperer.service;

import com.freeuni.coursewhisperer.data.api.dto.PersonalInformationDTO;
import com.freeuni.coursewhisperer.data.api.dto.PersonalInformationResponse;
import com.freeuni.coursewhisperer.data.api.dto.UpdatePersonalInformationDTO;
import com.freeuni.coursewhisperer.data.entity.PersonalInformationEntity;
import com.freeuni.coursewhisperer.data.entity.UserEntity;
import com.freeuni.coursewhisperer.data.mapper.PersonalInformationMapper;
import com.freeuni.coursewhisperer.exception.ExceptionFactory;
import com.freeuni.coursewhisperer.repository.PersonalInformationRepository;
import com.freeuni.coursewhisperer.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PersonalInformationService {

    private final PersonalInformationRepository personalInformationRepository;
    private final UserRepository userRepository;
    private final PersonalInformationMapper mapper;

    public PersonalInformationService(PersonalInformationRepository personalInformationRepository,
                                      UserRepository userRepository,
                                      PersonalInformationMapper mapper) {
        this.personalInformationRepository = personalInformationRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    public List<PersonalInformationResponse> getAllPersonalInformation() {
        return personalInformationRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    public PersonalInformationResponse getPersonalInformation(String username) {
        return mapper.toResponse(find(username));
    }

    @Transactional
    public PersonalInformationResponse createPersonalInformation(String username, PersonalInformationDTO dto) {
        UserEntity user = userRepository.findByUsername(username);
        if (user == null) {
            throw ExceptionFactory.UserNotFound();
        }
        if (personalInformationRepository.findByUserUsername(username) != null) {
            throw ExceptionFactory.PersonalInformationAlreadyExists();
        }
        return mapper.toResponse(personalInformationRepository.save(new PersonalInformationEntity(
                user, dto.getFirstName(), dto.getLastName(), dto.getYear(), dto.getFaculty(), user.getEmail())));
    }

    /** Fields that are missing in the request keep their old value. */
    @Transactional
    public PersonalInformationResponse updatePersonalInformation(String username, UpdatePersonalInformationDTO dto) {
        PersonalInformationEntity information = find(username);
        if (dto.getFirstName() != null) {
            information.setFirstName(dto.getFirstName());
        }
        if (dto.getLastName() != null) {
            information.setLastName(dto.getLastName());
        }
        if (dto.getYear() != null) {
            information.setYear(dto.getYear());
        }
        if (dto.getFaculty() != null) {
            information.setFaculty(dto.getFaculty());
        }
        return mapper.toResponse(information);
    }

    @Transactional
    public void deletePersonalInformation(String username) {
        personalInformationRepository.delete(find(username));
    }

    private PersonalInformationEntity find(String username) {
        PersonalInformationEntity information = personalInformationRepository.findByUserUsername(username);
        if (information == null) {
            throw ExceptionFactory.PersonalInformationNotFound();
        }
        return information;
    }
}

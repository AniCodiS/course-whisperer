package com.freeuni.coursewhisperer.service;

import com.freeuni.coursewhisperer.data.api.dto.ChangePasswordDTO;
import com.freeuni.coursewhisperer.data.api.dto.UpdateUserDTO;
import com.freeuni.coursewhisperer.data.api.dto.UserDTO;
import com.freeuni.coursewhisperer.data.api.dto.UserResponse;
import com.freeuni.coursewhisperer.data.entity.PersonalInformationEntity;
import com.freeuni.coursewhisperer.data.entity.UserEntity;
import com.freeuni.coursewhisperer.data.entity.UserScoreEntity;
import com.freeuni.coursewhisperer.data.mapper.UserResponseMapper;
import com.freeuni.coursewhisperer.exception.ExceptionFactory;
import com.freeuni.coursewhisperer.repository.PassedSubjectRepository;
import com.freeuni.coursewhisperer.repository.PersonalInformationRepository;
import com.freeuni.coursewhisperer.repository.UserRepository;
import com.freeuni.coursewhisperer.repository.UserScoreRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class UserService {

    private static final int MIN_PASSWORD_LENGTH = 8;
    // BCrypt can't hash more than this
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final PersonalInformationRepository personalInformationRepository;
    private final UserScoreRepository userScoreRepository;
    private final PassedSubjectRepository passedSubjectRepository;
    private final StudyGroupMemberService studyGroupMemberService;
    private final PasswordEncoder passwordEncoder;
    private final UserResponseMapper mapper;

    public UserService(UserRepository userRepository,
                       PersonalInformationRepository personalInformationRepository,
                       UserScoreRepository userScoreRepository,
                       PassedSubjectRepository passedSubjectRepository,
                       StudyGroupMemberService studyGroupMemberService,
                       PasswordEncoder passwordEncoder,
                       UserResponseMapper mapper) {
        this.userRepository = userRepository;
        this.personalInformationRepository = personalInformationRepository;
        this.userScoreRepository = userScoreRepository;
        this.passedSubjectRepository = passedSubjectRepository;
        this.studyGroupMemberService = studyGroupMemberService;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    public UserResponse getUserByUsername(String username) {
        return mapper.toResponse(findUser(username));
    }

    @Transactional
    public UserResponse createUser(UserDTO userDTO) {
        checkPassword(userDTO.getPassword());
        if (userRepository.existsByUsername(userDTO.getUsername())) {
            throw ExceptionFactory.UsernameAlreadyExists();
        }
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw ExceptionFactory.EmailAlreadyExists();
        }
        UserEntity user = new UserEntity();
        user.setEmail(userDTO.getEmail());
        user.setUsername(userDTO.getUsername());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        userRepository.save(user);
        // Everyone starts on the leaderboard with 0 points
        userScoreRepository.save(new UserScoreEntity(user.getUsername(), 0));
        return mapper.toResponse(user);
    }

    @Transactional
    public UserResponse updateUser(String username, UpdateUserDTO updateUserDTO) {
        UserEntity user = findUser(username);
        String email = updateUserDTO.getEmail();
        if (email.equals(user.getEmail())) {
            return mapper.toResponse(user);
        }
        if (userRepository.existsByEmail(email)) {
            throw ExceptionFactory.EmailAlreadyExists();
        }
        user.setEmail(email);
        PersonalInformationEntity information = personalInformationRepository.findByUserUsername(username);
        if (information != null) {
            information.setEmail(email);
        }
        return mapper.toResponse(user);
    }

    @Transactional
    public void changePassword(String username, ChangePasswordDTO changePasswordDTO) {
        UserEntity user = findUser(username);
        if (!passwordEncoder.matches(changePasswordDTO.getOldPassword(), user.getPassword())) {
            throw ExceptionFactory.OldPasswordDoesNotMatch();
        }
        if (!changePasswordDTO.getNewPassword().equals(changePasswordDTO.getConfirmNewPassword())) {
            throw ExceptionFactory.PasswordsDoNotMatch();
        }
        checkPassword(changePasswordDTO.getNewPassword());
        user.setPassword(passwordEncoder.encode(changePasswordDTO.getNewPassword()));
    }

    @Transactional
    public void deleteUser(String username) {
        UserEntity user = findUser(username);
        studyGroupMemberService.leaveAllGroups(username);
        personalInformationRepository.deleteByUserUsername(username);
        userScoreRepository.deleteByUsername(username);
        passedSubjectRepository.deleteByUsername(username);
        userRepository.delete(user);
    }

    private UserEntity findUser(String username) {
        UserEntity user = userRepository.findByUsername(username);
        if (user == null) {
            throw ExceptionFactory.UserNotFound();
        }
        return user;
    }

    private static void checkPassword(String password) {
        boolean valid = password.length() >= MIN_PASSWORD_LENGTH
                && password.getBytes(StandardCharsets.UTF_8).length <= MAX_PASSWORD_BYTES
                && password.chars().anyMatch(Character::isUpperCase)
                && password.chars().anyMatch(Character::isLowerCase)
                && password.chars().anyMatch(Character::isDigit)
                && password.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch) && !Character.isWhitespace(ch));
        if (!valid) {
            throw ExceptionFactory.NotValidPassword();
        }
    }
}

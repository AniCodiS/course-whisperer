package com.freeuni.coursewhisperer.controller;

import com.freeuni.coursewhisperer.data.api.dto.ChangePasswordDTO;
import com.freeuni.coursewhisperer.data.api.dto.LoginDTO;
import com.freeuni.coursewhisperer.data.api.dto.LoginResponse;
import com.freeuni.coursewhisperer.data.api.dto.UpdateUserDTO;
import com.freeuni.coursewhisperer.data.api.dto.UserDTO;
import com.freeuni.coursewhisperer.data.api.dto.UserResponse;
import com.freeuni.coursewhisperer.service.LoginService;
import com.freeuni.coursewhisperer.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final LoginService loginService;

    public UserController(UserService userService, LoginService loginService) {
        this.userService = userService;
        this.loginService = loginService;
    }

    @PostMapping("/create")
    public UserResponse createUser(@RequestBody @Valid UserDTO user) {
        return userService.createUser(user);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginDTO login) {
        return loginService.login(login);
    }

    @GetMapping("/all")
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/me")
    public UserResponse getMe(Principal principal) {
        return userService.getUserByUsername(principal.getName());
    }

    @PutMapping("/me")
    public UserResponse updateMe(Principal principal, @RequestBody @Valid UpdateUserDTO updateUserDTO) {
        return userService.updateUser(principal.getName(), updateUserDTO);
    }

    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(Principal principal, @RequestBody @Valid ChangePasswordDTO changePasswordDTO) {
        userService.changePassword(principal.getName(), changePasswordDTO);
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMe(Principal principal) {
        userService.deleteUser(principal.getName());
    }
}

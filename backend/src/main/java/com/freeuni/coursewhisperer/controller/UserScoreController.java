package com.freeuni.coursewhisperer.controller;

import com.freeuni.coursewhisperer.data.api.dto.UserScoreResponse;
import com.freeuni.coursewhisperer.service.UserScoreService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user-score")
public class UserScoreController {

    private final UserScoreService userScoreService;

    public UserScoreController(UserScoreService userScoreService) {
        this.userScoreService = userScoreService;
    }

    @GetMapping("/all")
    public List<UserScoreResponse> getLeaderboard() {
        return userScoreService.getLeaderboard();
    }

    @GetMapping("/get/{username}")
    public UserScoreResponse getScore(@PathVariable String username) {
        return userScoreService.getScore(username);
    }
}

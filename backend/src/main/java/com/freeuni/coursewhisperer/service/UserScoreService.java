package com.freeuni.coursewhisperer.service;

import com.freeuni.coursewhisperer.data.api.dto.UserScoreResponse;
import com.freeuni.coursewhisperer.data.entity.UserScoreEntity;
import com.freeuni.coursewhisperer.exception.ExceptionFactory;
import com.freeuni.coursewhisperer.repository.UserScoreRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Reads the leaderboard. Scores only change through votes, see {@link PostService#vote}. */
@Service
public class UserScoreService {

    private final UserScoreRepository userScoreRepository;

    public UserScoreService(UserScoreRepository userScoreRepository) {
        this.userScoreRepository = userScoreRepository;
    }

    public List<UserScoreResponse> getLeaderboard() {
        return userScoreRepository.findAllByOrderByScoreDescUsernameAsc().stream()
                .map(score -> new UserScoreResponse(score.getUsername(), score.getScore()))
                .toList();
    }

    public UserScoreResponse getScore(String username) {
        UserScoreEntity score = userScoreRepository.findByUsername(username);
        if (score == null) {
            throw ExceptionFactory.UserScoreNotFound();
        }
        return new UserScoreResponse(score.getUsername(), score.getScore());
    }
}

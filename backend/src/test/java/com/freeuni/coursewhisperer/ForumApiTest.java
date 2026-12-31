package com.freeuni.coursewhisperer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ForumApiTest extends IntegrationTest {

    private long createPost(String author) throws Exception {
        return read(call(author, post("/api/post/create"),
                Map.of("subject", "Physics", "type", "POST", "content", "Hello")).andExpect(status().isOk()))
                .get("id").asLong();
    }

    private void vote(String voter, long postId, String vote, int up, int down) throws Exception {
        call(voter, put("/api/post/vote/" + postId).param("vote", vote))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.upVote").value(up))
                .andExpect(jsonPath("$.downVote").value(down));
    }

    private void expectScore(String username, int score) throws Exception {
        call(username, get("/api/user-score/get/" + username)).andExpect(jsonPath("$.score").value(score));
    }

    @Test
    void authorIsTheLoggedInUserWhateverTheRequestSays() throws Exception {
        String author = signUp();
        call(author, post("/api/post/create"),
                Map.of("username", "johndoe", "type", "POST", "content", "Hello"))
                .andExpect(jsonPath("$.username").value(author));
    }

    @Test
    void votesCanBeTakenBackAndReplaced() throws Exception {
        String author = signUp();
        String voter = signUp();
        long id = createPost(author);

        vote(voter, id, "DOWNVOTE", 0, 1);
        expectScore(author, -1);
        vote(voter, id, "UPVOTE", 1, 0);
        expectScore(author, 1);
        vote(voter, id, "UPVOTE", 0, 0);
        expectScore(author, 0);
    }

    @Test
    void votesAtTheSameTimeAreAllCounted() throws Exception {
        String author = signUp();
        long id = createPost(author);
        List<Callable<Object>> votes = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            String token = login(signUp(), PASSWORD);
            votes.add(() -> mvc.perform(put("/api/post/vote/" + id).param("vote", "UPVOTE")
                    .header("Authorization", "Bearer " + token)).andExpect(status().isOk()));
        }
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            for (var result : pool.invokeAll(votes)) {
                result.get();
            }
        } finally {
            pool.shutdown();
        }
        expectScore(author, 8);
    }

    @Test
    void onlyTheAuthorChangesOrDeletesAPost() throws Exception {
        String author = signUp();
        String other = signUp();
        long id = createPost(author);
        call(other, put("/api/post/" + id).param("comment", "Nice")).andExpect(status().isOk());
        vote(other, id, "UPVOTE", 1, 0);

        call(other, put("/api/post/update/" + id).param("content", "Hacked")).andExpect(status().isForbidden());
        call(other, delete("/api/post/delete/" + id)).andExpect(status().isForbidden());
        call(author, delete("/api/post/delete/" + id)).andExpect(status().isNoContent());
        call(author, get("/api/comment/" + id + "/all")).andExpect(jsonPath("$").isEmpty());
        call(author, delete("/api/post/delete/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void onlyTheAuthorDeletesAComment() throws Exception {
        String author = signUp();
        long postId = createPost(author);
        long commentId = read(call(author, put("/api/post/" + postId).param("comment", "Mine"))).get("id").asLong();

        call(signUp(), delete("/api/comment/remove/" + commentId)).andExpect(status().isForbidden());
        call(author, delete("/api/comment/remove/" + commentId)).andExpect(status().isNoContent());
    }

    @Test
    void searchFindsSeededPosts() throws Exception {
        call(signUp(), get("/api/post/search").param("subject", "math").param("type", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].username", hasItem("johndoe")));
    }
}

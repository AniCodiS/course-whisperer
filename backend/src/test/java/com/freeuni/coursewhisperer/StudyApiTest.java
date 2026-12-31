package com.freeuni.coursewhisperer;
import com.freeuni.coursewhisperer.data.entity.PrerequisiteEntity;
import com.freeuni.coursewhisperer.repository.PrerequisiteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class StudyApiTest extends IntegrationTest {

    @Autowired
    private PrerequisiteRepository prerequisites;

    @Test
    void lastPlaceInAGroupIsGivenOnlyOnce() throws Exception {
        String creator = signUp();
        String group = "group-" + creator;
        call(creator, post("/api/study-group/create"),
                Map.of("groupName", group, "subjectName", "Physics", "meetingTime", "2027-01-10T18:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.creatorUsername").value(creator));

        List<Callable<Integer>> joins = new ArrayList<>();
        for (int i = 0; i < 13; i++) {
            String token = login(signUp(), PASSWORD);
            joins.add(() -> mvc.perform(post("/api/study-group-member/join").contentType("application/json")
                    .content(json.writeValueAsString(Map.of("groupName", group)))
                    .header("Authorization", "Bearer " + token)).andReturn().getResponse().getStatus());
        }
        List<Integer> statuses = new ArrayList<>();
        ExecutorService pool = Executors.newFixedThreadPool(13);
        try {
            for (var result : pool.invokeAll(joins)) {
                statuses.add(result.get());
            }
        } finally {
            pool.shutdown();
        }
        assertThat(statuses).filteredOn(status -> status == 200).hasSize(10);
        assertThat(statuses).filteredOn(status -> status == 409).hasSize(3);
        call(creator, get("/api/study-group/get/" + group)).andExpect(jsonPath("$.currentMemberCount").value(10));

        call(signUp(), delete("/api/study-group/delete/" + group)).andExpect(status().isForbidden());
        call(creator, delete("/api/study-group/delete/" + group)).andExpect(status().isNoContent());
    }

    @Test
    void joiningTwiceAndLeavingTwiceAreRejected() throws Exception {
        String username = signUp();
        var group = Map.of("groupName", "Math Enthusiasts");
        call(username, post("/api/study-group-member/join"), group).andExpect(status().isOk());
        call(username, post("/api/study-group-member/join"), group).andExpect(status().isConflict());
        call(username, post("/api/study-group-member/leave"), group).andExpect(status().isNoContent());
        call(username, post("/api/study-group-member/leave"), group).andExpect(status().isNotFound());
    }

    @Test
    void gradesBelongToTheirStudent() throws Exception {
        String student = signUp();
        long id = read(call(student, post("/api/passedSubject/create-subject"),
                Map.of("subject", "MATH101", "gradeScore", 85))
                .andExpect(jsonPath("$.grade").value("B"))
                .andExpect(jsonPath("$.subjectName").value("Mathematics"))).get("id").asLong();

        call(student, post("/api/passedSubject/create-subject"), Map.of("subject", "PHYS101", "gradeScore", 101))
                .andExpect(status().isBadRequest());
        call(signUp(), delete("/api/passedSubject/remove/" + id)).andExpect(status().isForbidden());
        call(student, get("/api/passedSubject/retrieve-subjects")).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void suggestionsSkipPassedSubjectsAndMissingPrerequisites() throws Exception {
        var rule = prerequisites.save(new PrerequisiteEntity("PHYS101", "MATH101"));
        try {
            String student = signUp();
            call(student, post("/api/passedSubject/create-subject"), Map.of("subject", "MATH101", "gradeScore", 40));
            call(student, get("/api/subject/choose"))
                    .andExpect(jsonPath("$[*].code", hasItem("MATH101")))
                    .andExpect(jsonPath("$[*].code", not(hasItem("PHYS101"))));

            long id = read(call(student, get("/api/passedSubject/retrieve-subjects"))).get(0).get("id").asLong();
            call(student, put("/api/passedSubject/" + id), Map.of("subject", "MATH101", "gradeScore", 95))
                    .andExpect(jsonPath("$.grade").value("A"));
            call(student, get("/api/subject/choose"))
                    .andExpect(jsonPath("$[*].code", not(hasItem("MATH101"))))
                    .andExpect(jsonPath("$[*].code", hasItem("PHYS101")));
        } finally {
            prerequisites.delete(rule);
        }
    }

    @Test
    void gpaIsWeightedByCredits() throws Exception {
        String student = signUp();
        double gpa = read(call(student, post("/api/gpa-calculator/calculate"), Map.of("courses", List.of(
                Map.of("subjectName", "Mathematics", "grade", "A"),
                Map.of("subjectName", "Art", "grade", "F")))).andExpect(status().isOk())).get("gpa").asDouble();
        assertThat(gpa).isEqualTo(4.0 * 4 / 7);

        call(student, post("/api/gpa-calculator/calculate"), Map.of("courses", List.of(
                Map.of("subjectName", "Alchemy", "grade", "A")))).andExpect(status().isNotFound());
    }

    @Test
    void searchWorksWithAndWithoutFilters() throws Exception {
        String student = signUp();
        call(student, get("/api/subject/search")).andExpect(jsonPath("$.length()").value(10));
        call(student, get("/api/subject/search").param("subjectName", "Phys").param("schoolName", "")
                .param("creditScore", "").param("lecturer", "").param("semester", ""))
                .andExpect(jsonPath("$[0].code").value("PHYS101"));
    }
}

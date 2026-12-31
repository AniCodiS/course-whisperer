package com.freeuni.coursewhisperer;
import com.freeuni.coursewhisperer.data.enums.EUserRole;
import com.freeuni.coursewhisperer.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserApiTest extends IntegrationTest {

    @Autowired
    private UserRepository users;

    @Test
    void withoutATokenNothingIsVisible() throws Exception {
        mvc.perform(get("/api/post/all")).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/user/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/post/all").header("Authorization", "Bearer made.up.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void passwordIsStoredAsAHashAndNeverReturned() throws Exception {
        String username = signUp();

        assertThat(users.findByUsername(username).getPassword()).startsWith("$2").doesNotContain(PASSWORD);
        call(username, get("/api/user/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void seededUserCanLogInAfterTheMigrationHashedThePassword() throws Exception {
        assertThat(users.findByUsername("johndoe").getPassword()).startsWith("$2");
        assertThat(login("johndoe", "Password1!")).isNotBlank();
    }

    @Test
    void wrongPasswordAndUnknownUserGetTheSameAnswer() throws Exception {
        String username = signUp();
        for (String name : List.of(username, "nobody")) {
            mvc.perform(post("/api/user/login").contentType("application/json")
                            .content(json.writeValueAsString(Map.of("username", name, "password", "Wrong123!"))))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.messageDescription").value("Wrong username or password"));
        }
    }

    @Test
    void weakPasswordAndTakenUsernameAreRejected() throws Exception {
        mvc.perform(post("/api/user/create").contentType("application/json")
                        .content("{\"username\":\"weak\",\"email\":\"weak@example.com\",\"password\":\"password\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/user/create").contentType("application/json")
                        .content("{\"username\":\"johndoe\",\"email\":\"new@example.com\",\"password\":\"Secret123!\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void passwordChangeNeedsTheOldPassword() throws Exception {
        String username = signUp();
        call(username, put("/api/user/me/password"), Map.of("oldPassword", "Wrong123!",
                "newPassword", "Newer123!", "confirmNewPassword", "Newer123!")).andExpect(status().isBadRequest());
        call(username, put("/api/user/me/password"), Map.of("oldPassword", PASSWORD,
                "newPassword", "Newer123!", "confirmNewPassword", "Newer123!")).andExpect(status().isNoContent());
        assertThat(login(username, "Newer123!")).isNotBlank();
    }

    @Test
    void onlyAdminsSeeAllUsersAndChangeSubjects() throws Exception {
        String username = signUp();
        call(username, get("/api/user/all")).andExpect(status().isForbidden());
        call(username, delete("/api/subject/remove/ART101")).andExpect(status().isForbidden());

        var admin = users.findByUsername(username);
        admin.setRole(EUserRole.ADMIN);
        users.save(admin);
        call(username, get("/api/user/all")).andExpect(status().isOk());
    }

    @Test
    void deletingAnAccountAlsoRemovesItsData() throws Exception {
        String username = signUp();
        call(username, post("/api/personal-information/me"), Map.of("firstName", "Nino", "lastName", "Test"))
                .andExpect(status().isOk());
        call(username, post("/api/study-group-member/join"), Map.of("groupName", "Geo Geniuses"))
                .andExpect(status().isOk());

        call(username, delete("/api/user/me")).andExpect(status().isNoContent());

        assertThat(users.findByUsername(username)).isNull();
        String other = signUp();
        call(other, get("/api/study-group/get/Geo Geniuses")).andExpect(jsonPath("$.currentMemberCount").value(8));
        call(other, get("/api/user-score/get/" + username)).andExpect(status().isNotFound());
    }

    @Test
    void adminManagesLecturersAndSubjects() throws Exception {
        String username = signUp();
        var admin = users.findByUsername(username);
        admin.setRole(EUserRole.ADMIN);
        users.save(admin);

        var lecturer = Map.of("lecturerName", "Dr. Test", "department", "CS", "email", "test@example.com");
        call(username, post("/api/lecturer/create"), lecturer).andExpect(status().isOk());
        call(username, post("/api/lecturer/create"), lecturer).andExpect(status().isConflict());
        call(username, put("/api/lecturer/update/test@example.com"),
                Map.of("lecturerName", "Prof. Test", "department", "CS", "email", "test@example.com"))
                .andExpect(status().isOk());
        call(username, get("/api/lecturer/get/test@example.com"))
                .andExpect(jsonPath("$.lecturerName").value("Prof. Test"));

        call(username, post("/api/subject/create"), Map.of("code", "TEST1", "name", "Testing",
                "lecturer", "test@example.com", "semester", "ODD", "creditScore", 5)).andExpect(status().isOk());
        call(username, put("/api/subject/TEST1"), Map.of("creditScore", 6))
                .andExpect(jsonPath("$.name").value("Testing"))
                .andExpect(jsonPath("$.creditScore").value(6));
        call(username, delete("/api/subject/remove/TEST1")).andExpect(status().isOk());
        call(username, delete("/api/lecturer/delete/test@example.com")).andExpect(status().isOk());
        call(username, get("/api/lecturer/get/test@example.com")).andExpect(status().isNotFound());
    }

    @Test
    void everyUserIsOnTheLeaderboard() throws Exception {
        // This seeded user had no score before the migration
        call(signUp(), get("/api/user-score/get/emilybrown")).andExpect(jsonPath("$.score").value(0));
    }
}

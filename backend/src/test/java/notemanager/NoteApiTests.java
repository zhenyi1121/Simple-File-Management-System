package notemanager;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class NoteApiTests {
    @Autowired MockMvc api;
    @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;

    private MockHttpSession signup(String name) throws Exception {
        return (MockHttpSession) api.perform(post("/api/auth/signup").contentType("application/json")
                .content(credentials(name))).andExpect(status().isCreated())
            .andReturn().getRequest().getSession(false);
    }

    private String credentials(String name) {
        return "{\"username\":\"" + name + "\",\"password\":\"test-password\"}";
    }

    @Test
    void createReadUpdateAndDelete() throws Exception {
        var owner = signup("owner");
        var guest = signup("guest");
        api.perform(get("/api/notes")).andExpect(status().isUnauthorized());
        String path = api.perform(post("/api/notes").session(owner).contentType("application/json")
                .content("{\"title\":\"First\",\"content\":\"Hello\"}"))
            .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");
        api.perform(get(path).session(owner)).andExpect(jsonPath("$.content").value("Hello"));
        api.perform(put(path).session(owner).contentType("application/json")
                .content("{\"title\":\"Edited\",\"content\":\"Updated text\"}"))
            .andExpect(status().isOk());
        api.perform(get("/api/notes").session(owner)).andExpect(jsonPath("$[0].title").value("Edited"));
        api.perform(get("/api/notes").session(guest)).andExpect(jsonPath("$.length()").value(0));
        api.perform(get(path).session(guest)).andExpect(status().isNotFound());
        api.perform(put(path).session(guest).contentType("application/json")
                .content("{\"title\":\"Other\",\"content\":\"Other\"}")).andExpect(status().isNotFound());
        api.perform(delete(path).session(guest)).andExpect(status().isNotFound());
        api.perform(delete(path).session(owner)).andExpect(status().isNoContent());
        api.perform(get(path).session(owner)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsBlankTitle() throws Exception {
        var owner = signup("writer");
        api.perform(post("/api/notes").session(owner).contentType("application/json")
                .content("{\"title\":\"  \",\"content\":\"Hello\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void legacyAccountKeepsSpellingFromFirstSuccessfulLogin() throws Exception {
        signup("returning");
        jdbc.update("update accounts set display_username = null where username = ?", "returning");
        for (String spelling : new String[] { "Returning", "RETURNING" }) {
            api.perform(post("/api/auth/login").contentType("application/json").content(credentials(spelling)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.username").value("Returning"));
        }
    }

    @Test
    void accountLifecycle() throws Exception {
        var session = signup("Alice");
        api.perform(get("/api/auth/me").session(session)).andExpect(jsonPath("$.username").value("Alice"));
        api.perform(post("/api/auth/signup").contentType("application/json").content(credentials("ALICE")))
            .andExpect(status().isConflict());
        api.perform(post("/api/auth/logout").session(session)).andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertTrue(session.isInvalid());
        api.perform(post("/api/auth/login").contentType("application/json")
                .content(credentials("alice").replace("test-password", "incorrect-password")))
            .andExpect(status().isUnauthorized());
        api.perform(post("/api/auth/login").contentType("application/json").content(credentials("alice")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.username").value("Alice"));
    }
}

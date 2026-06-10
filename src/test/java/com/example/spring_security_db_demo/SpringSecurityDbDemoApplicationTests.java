package com.example.spring_security_db_demo;

import com.example.spring_security_db_demo.model.User;
import com.example.spring_security_db_demo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SpringSecurityDbDemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    void contextLoads() {
    }

    @Test
    void testRegisterPageIsPublic() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));
    }

    @Test
    void testRegistrationSuccess() throws Exception {
        String testUser = "register_test_user_" + System.currentTimeMillis();

        mockMvc.perform(post("/register")
                        .param("username", testUser)
                        .param("password", "testPass123")
                        .param("confirmPassword", "testPass123")
                        .with(SecurityMockMvcRequestPostProcessors.csrf())) // Add CSRF token
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        // Verify it exists in the database
        Optional<User> userOpt = userRepository.findByUsername(testUser);
        assertTrue(userOpt.isPresent());
        User user = userOpt.get();
        assertEquals(testUser, user.getUsername());
        assertTrue(user.isEnabled());
        assertTrue(user.getRoles().contains("USER"));
        assertFalse(user.getRoles().contains("ADMIN"));
    }

    @Test
    void testRegistrationPasswordsMismatch() throws Exception {
        mockMvc.perform(post("/register")
                        .param("username", "someUser")
                        .param("password", "testPass123")
                        .param("confirmPassword", "differentPass")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("error"))
                .andExpect(model().attribute("error", "Les mots de passe ne correspondent pas."));
    }

    @Test
    void testRegistrationUserExists() throws Exception {
        // "user" already exists via DataInitializer
        mockMvc.perform(post("/register")
                        .param("username", "user")
                        .param("password", "password")
                        .param("confirmPassword", "password")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("error"))
                .andExpect(model().attribute("error", "Ce nom d'utilisateur est déjà pris."));
    }
}

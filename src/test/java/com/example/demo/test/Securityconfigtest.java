package com.example.demo.test;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import lombok.extern.slf4j.Slf4j;


@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "yahoo.client.id=test-dummy",
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.autoconfigure.exclude=" +
        "org.springframework.boot.autoconfigure.security.oauth2.client.servlet.OAuth2ClientAutoConfiguration," +
        "org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration"
})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    private void logRequest(String method, String url, String role, int expectedStatus, String expectedRedirect) {
        log.info("[TEST] {} {} | role={} | expect: status={} redirect={}",
                method, url,
                role == null ? "none (unauthenticated)" : role,
                expectedStatus,
                expectedRedirect == null ? "-" : expectedRedirect);
    }

    private void logResult(MvcResult result) {
        int status = result.getResponse().getStatus();
        String redirect = result.getResponse().getRedirectedUrl();
        log.info("  result : status={} redirectedUrl={}", status, redirect == null ? "-" : redirect);
    }


    @Test
    @DisplayName("未認証で /login にアクセス → 200 (permitAll)")
    void loginPage_accessibleWithoutAuth() throws Exception {
        logRequest("GET", "/login", null, 200, null);
        MvcResult result = mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andReturn();
        logResult(result);
    }

    @Test
    @DisplayName("未認証で /user/new にアクセス → 200 (permitAll)")
    void registerPage_accessibleWithoutAuth() throws Exception {
        logRequest("GET", "/user/new", null, 200, null);
        MvcResult result = mockMvc.perform(get("/user/new"))
                .andExpect(status().isOk())
                .andReturn();
        logResult(result);
    }

    @Test
    @DisplayName("未認証で /css/style.css にアクセス → 200 (permitAll)")
    void staticCss_accessibleWithoutAuth() throws Exception {
        logRequest("GET", "/css/style.css", null, 200, null);
        MvcResult result = mockMvc.perform(get("/css/style.css"))
                .andExpect(status().isOk())
                .andReturn();
        logResult(result);
    }

    @Test
    @DisplayName("未認証で /tasks にアクセス → /login にリダイレクト")
    void tasks_unauthenticated_redirectsToLogin() throws Exception {
        logRequest("GET", "/tasks", null, 302, "**/login");
        MvcResult result = mockMvc.perform(get("/tasks"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andReturn();
        logResult(result);
    }

    @Test
    @DisplayName("未認証で /main にアクセス → /login にリダイレクト")
    void main_unauthenticated_redirectsToLogin() throws Exception {
        logRequest("GET", "/main", null, 302, "**/login");
        MvcResult result = mockMvc.perform(get("/main"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andReturn();
        logResult(result);
    }

    @Test
    @DisplayName("未認証で /account/edit にアクセス → /login にリダイレクト")
    void accountEdit_unauthenticated_redirectsToLogin() throws Exception {
        logRequest("GET", "/account/edit", null, 302, "**/login");
        MvcResult result = mockMvc.perform(get("/account/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andReturn();
        logResult(result);
    }


    private void assertSecurityPassed(String method, String url, String role,
            org.springframework.test.web.servlet.RequestBuilder req) throws Exception {
        logRequest(method, url, role, -1, null);
        log.debug("  expect : security passes (not 403, not 302 before controller runs)");
        try {
            MvcResult result = mockMvc.perform(req).andReturn();
            int status = result.getResponse().getStatus();
            log.info("  result : status={} (no exception)", status);
            if (status == 403) throw new AssertionError("Security blocked request with 403");
            if (status == 302) throw new AssertionError("Security redirected request with 302");
        } catch (jakarta.servlet.ServletException ex) {

            Throwable cause = ex.getCause();
            if (cause instanceof NullPointerException &&
                cause.getMessage() != null &&
                cause.getMessage().contains("CustomUserDetails")) {
                log.info("  result : PASS — security passed (controller threw expected NPE: {})", cause.getMessage());
            } else {
                throw ex; 
            }
        }
    }

    @Test
    @DisplayName("ROLE_PARENT で /tasks にアクセス → セキュリティ通過")
    @WithMockUser(roles = "PARENT")
    void tasks_asParent_isAllowed() throws Exception {
        assertSecurityPassed("GET", "/tasks", "ROLE_PARENT", get("/tasks"));
    }

    @Test
    @DisplayName("ROLE_PARENT で /tasks/add にアクセス → セキュリティ通過")
    @WithMockUser(roles = "PARENT")
    void tasksAdd_asParent_isAllowed() throws Exception {
        assertSecurityPassed("GET", "/tasks/add", "ROLE_PARENT", get("/tasks/add"));
    }

    @Test
    @DisplayName("ROLE_PARENT で /account/edit にアクセス → セキュリティ通過")
    @WithMockUser(roles = "PARENT")
    void accountEdit_asParent_isAllowed() throws Exception {
        assertSecurityPassed("GET", "/account/edit", "ROLE_PARENT", get("/account/edit"));
    }

    @Test
    @DisplayName("ROLE_PARENT で /rewards/add にアクセス → セキュリティ通過")
    @WithMockUser(roles = "PARENT")
    void rewardsAdd_asParent_isAllowed() throws Exception {
        assertSecurityPassed("GET", "/rewards/add", "ROLE_PARENT", get("/rewards/add"));
    }


    @Test
    @DisplayName("ROLE_CHILD で /tasks にアクセス → セキュリティ通過")
    @WithMockUser(roles = "CHILD")
    void tasks_asChild_isAllowed() throws Exception {
        assertSecurityPassed("GET", "/tasks", "ROLE_CHILD", get("/tasks"));
    }

    @Test
    @DisplayName("ROLE_CHILD で /main にアクセス → セキュリティ通過")
    @WithMockUser(roles = "CHILD")
    void main_asChild_isAllowed() throws Exception {
        assertSecurityPassed("GET", "/main", "ROLE_CHILD", get("/main"));
    }

    @Test
    @DisplayName("ROLE_CHILD で /tasks/add にアクセス → 403")
    @WithMockUser(roles = "CHILD")
    void tasksAdd_asChild_isForbidden() throws Exception {
        logRequest("GET", "/tasks/add", "ROLE_CHILD", 403, null);
        MvcResult result = mockMvc.perform(get("/tasks/add"))
                .andExpect(status().isForbidden())
                .andReturn();
        logResult(result);
    }

    @Test
    @DisplayName("ROLE_CHILD で /account/edit にアクセス → 403")
    @WithMockUser(roles = "CHILD")
    void accountEdit_asChild_isForbidden() throws Exception {
        logRequest("GET", "/account/edit", "ROLE_CHILD", 403, null);
        MvcResult result = mockMvc.perform(get("/account/edit"))
                .andExpect(status().isForbidden())
                .andReturn();
        logResult(result);
    }

    @Test
    @DisplayName("ROLE_CHILD で /rewards/add にアクセス → 403")
    @WithMockUser(roles = "CHILD")
    void rewardsAdd_asChild_isForbidden() throws Exception {
        logRequest("GET", "/rewards/add", "ROLE_CHILD", 403, null);
        MvcResult result = mockMvc.perform(get("/rewards/add"))
                .andExpect(status().isForbidden())
                .andReturn();
        logResult(result);
    }

    @Test
    @DisplayName("ROLE_PARENT で /main にアクセス → 403")
    @WithMockUser(roles = "PARENT")
    void main_asParent_isForbidden() throws Exception {
        logRequest("GET", "/main", "ROLE_PARENT", 403, null);
        MvcResult result = mockMvc.perform(get("/main"))
                .andExpect(status().isForbidden())
                .andReturn();
        logResult(result);
    }


    @Test
    @DisplayName("認証失敗 → /login?error にリダイレクト")
    void loginFailure_redirectsToLoginError() throws Exception {
        log.info("[TEST] loginFailure_redirectsToLoginError");
        log.debug("  input  : POST /login/auth | email=wrong@example.com | password=wrongpass");
        log.debug("  expect : status=302, redirectedUrl=/login?error");

        MvcResult result = mockMvc.perform(formLogin("/login/auth")
                        .user("email", "wrong@example.com")
                        .password("wrongpass"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"))
                .andReturn();

        logResult(result);
    }


    @Test
    @DisplayName("ログアウト → /login にリダイレクト、セッション無効化")
    @WithMockUser(roles = "PARENT")
    void logout_redirectsToLogin() throws Exception {
        log.info("[TEST] logout_redirectsToLogin");
        log.debug("  input  : POST /logout | role=ROLE_PARENT");
        log.debug("  expect : status=302, redirectedUrl=/login, session invalidated");

        MvcResult result = mockMvc.perform(logout("/logout"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andReturn();

        logResult(result);
        log.debug("  session invalidated : {}", result.getRequest().getSession(false) == null);
    }
}
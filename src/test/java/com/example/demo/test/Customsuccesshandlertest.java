package com.example.demo.test;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.example.demo.component.CustomAuthSuccessHandler;
import com.example.demo.entity.User;
import com.example.demo.model.CustomUserDetails;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class CustomAuthSuccessHandlerTest {

    @InjectMocks
    private CustomAuthSuccessHandler handler;

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private Authentication authentication;
    @Mock private HttpSession session;
    @Mock private CustomUserDetails userDetails;
    @Mock private User user;

    @BeforeEach
    void setUp() {
        when(request.getSession()).thenReturn(session);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUser()).thenReturn(user);
        when(user.getName()).thenReturn("テストユーザー");
        log.debug("[setUp] Mock user name = 'テストユーザー'");
    }

    // ──────────────────────────────────────────────────────────────────────
    // ROLE_PARENT
    // ──────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("ROLE_PARENT でログイン → /tasks にリダイレクト")
    void parent_redirectsToTasks() throws IOException {
        Collection<GrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority("ROLE_PARENT"));
        doReturn(authorities).when(authentication).getAuthorities();

        log.info("[TEST] parent_redirectsToTasks");
        log.debug("  input  : authorities = {}", authorities);
        log.debug("  expect : sendRedirect(\"/tasks\") called once");
        log.debug("  expect : sendRedirect(\"/main\")  never called");

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(response).sendRedirect("/tasks");
        verify(response, never()).sendRedirect("/main");

        log.info("  result : PASS — redirect to /tasks verified");
    }

    // ──────────────────────────────────────────────────────────────────────
    // ROLE_CHILD
    // ──────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("ROLE_CHILD でログイン → /main にリダイレクト")
    void child_redirectsToMain() throws IOException {
        Collection<GrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority("ROLE_CHILD"));
        doReturn(authorities).when(authentication).getAuthorities();

        log.info("[TEST] child_redirectsToMain");
        log.debug("  input  : authorities = {}", authorities);
        log.debug("  expect : sendRedirect(\"/main\")  called once");
        log.debug("  expect : sendRedirect(\"/tasks\") never called");

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(response).sendRedirect("/main");
        verify(response, never()).sendRedirect("/tasks");

        log.info("  result : PASS — redirect to /main verified");
    }

    // ──────────────────────────────────────────────────────────────────────
    // Session attribute
    // ──────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("ログイン成功時にセッションへ successMessage が設定される")
    void setsSuccessMessageInSession() throws IOException {
        Collection<GrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority("ROLE_PARENT"));
        doReturn(authorities).when(authentication).getAuthorities();

        String expectedMessage = "✅ テストユーザーさん、ログインしました";

        log.info("[TEST] setsSuccessMessageInSession");
        log.debug("  input  : user.getName() = 'テストユーザー'");
        log.debug("  expect : session.setAttribute(\"successMessage\", \"{}\")", expectedMessage);

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(session).setAttribute(eq("successMessage"), eq(expectedMessage));

        log.info("  result : PASS — session attribute 'successMessage' = \"{}\"", expectedMessage);
    }

    @Test
    @DisplayName("successMessage のキーが 'successMessage' であること")
    void successMessageKey_isCorrect() throws IOException {
        Collection<GrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority("ROLE_CHILD"));
        doReturn(authorities).when(authentication).getAuthorities();
        when(user.getName()).thenReturn("こどもユーザー");

        log.info("[TEST] successMessageKey_isCorrect");
        log.debug("  input  : user.getName() overridden = 'こどもユーザー'");
        log.debug("  expect : session attribute key = 'successMessage', value contains 'こどもユーザー'");

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(session).setAttribute(eq("successMessage"), contains("こどもユーザー"));

        log.info("  result : PASS — key='successMessage', value contains 'こどもユーザー'");
    }

    // ──────────────────────────────────────────────────────────────────────
    // Edge: no authority
    // ──────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("ロールなしのユーザー → /main にフォールスルー")
    void noRole_fallsThroughToMain() throws IOException {
        doReturn(List.of()).when(authentication).getAuthorities();

        log.info("[TEST] noRole_fallsThroughToMain");
        log.debug("  input  : authorities = [] (empty)");
        log.debug("  expect : sendRedirect(\"/main\")  called (else branch)");
        log.debug("  expect : sendRedirect(\"/tasks\") never called");

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(response).sendRedirect("/main");
        verify(response, never()).sendRedirect("/tasks");

        log.info("  result : PASS — empty role falls through to /main");
    }
}
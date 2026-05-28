package com.example.demo.component;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.example.demo.model.CustomUserDetails;

@Component
public class CustomAuthSuccessHandler implements AuthenticationSuccessHandler {

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request,
			HttpServletResponse response,
			Authentication auth) throws IOException {
		System.out.println("CustomSuccessHandler fired");

		HttpSession session = request.getSession();
		CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
		String name = userDetails.getUser().getName();
		session.setAttribute("successMessage", "✅ " + name + "さん、ログインしました");

		var authorities = auth.getAuthorities();
		if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_PARENT"))) {
			response.sendRedirect("/tasks");
		} else {
			response.sendRedirect("/main");
		}
	}
}

package com.prms.config;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomAuthenticationSuccessHandler
        implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        String role =
                authentication.getAuthorities()
                        .iterator()
                        .next()
                        .getAuthority();

        if ("ROLE_ADMIN".equals(role)) {

        	response.sendRedirect(
        	        request.getContextPath()
        	                + "/admin/dashboard");

        } else if ("ROLE_EMPLOYEE".equals(role)) {

            response.sendRedirect("/employee/dashboard");

        } else if ("ROLE_PROJECT_MANAGER".equals(role)) {

            response.sendRedirect("/manager/dashboard");

        } else {

            response.sendRedirect("/auth/login");
        }
    }
}
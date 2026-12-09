package com.ttt.di.security;

import com.ttt.domain.service.impl.AuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.GenericFilterBean;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class AuthFilter extends GenericFilterBean {

    private final AuthService authService;

    public AuthFilter(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {


        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;



//      todo ap 8/10 включить, снять комменты


        String authHeader = httpRequest.getHeader(HttpHeaders.AUTHORIZATION);


        UUID userId = authService.authorize(authHeader);


        if (httpRequest.getRequestURI().equals("/auth/sign-up") ||
                httpRequest.getRequestURI().equals("/auth/sign-in")

        ) {
            chain.doFilter(request, response);
            return;
        }

        if (httpRequest.getRequestURI().equals("/auth/login")) {
            httpResponse.setHeader("WWW-Authenticate", "Basic realm=\"api-" + System.currentTimeMillis() + "\"");
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }


        if (userId == null) {

            httpResponse.setHeader("WWW-Authenticate", "Basic realm=\"api\"");
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }


        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                userId, null, List.of());


        SecurityContextHolder.getContext().setAuthentication(authentication);


        httpRequest.setAttribute("userId", userId);
        chain.doFilter(request, response);
        }
}
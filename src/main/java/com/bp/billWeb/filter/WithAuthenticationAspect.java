package com.bp.billWeb.filter;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.bp.billWeb.exceptions.HttpException;
import com.bp.billWeb.helpers.BillRegisterHelper;
import com.bp.billWeb.helpers.MessageHelper;
import com.bp.billWeb.helpers.UserAgentHelper;
import com.bp.billWeb.helpers.query.DataFilter;
import com.bp.billWeb.helpers.query.DataFormatTypeFilter;
import com.bp.billWeb.helpers.query.DataOperatorTypeFilter;
import com.bp.billWeb.helpers.query.DataTypeFilter;
import com.bp.billWeb.models.QueryMode;
import com.bp.billWeb.models.Session;
import com.bp.billWeb.services.SessionService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Aspect
@Component
public class WithAuthenticationAspect {

    private static final Logger logger = LogManager.getLogger(PreRequestFilter.class);

    @Autowired
    private SessionService sessionService;

    @Autowired
    private HttpServletRequest request;

    @Autowired
    private HttpServletResponse response;

    @Autowired
    private UserAgentHelper userAgentHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Before("@within(withAuthentication) || @annotation(withAuthentication)")
    public Boolean authenticate(WithAuthentication withAuthentication) throws Exception {
        try {
            List<String> requiredRoles = new ArrayList<String>(Arrays.asList(withAuthentication.roles()));
            String authHeader = request.getHeader("Authorization");
            final Cookie[] cookies = request.getCookies();
            return isAuthenticated(authHeader, cookies, requiredRoles);
        } catch (Exception e) {
            throw e;
        }
    }

    public Boolean isAuthenticated(String authHeader, Cookie[] cookies, List<String> requiredRoles) throws Exception {
        String authCookieValue = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            authCookieValue = authHeader.substring(7);
        }
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("auth")) {
                    authCookieValue = cookie.getValue();
                }
            }
        }
        try {
            if (authCookieValue != null) {

                List<DataFilter> sessionDataFilters = new ArrayList<DataFilter>();

                sessionDataFilters.add(new DataFilter("f2", "s.auth_token", DataTypeFilter.FILTER,
                        DataOperatorTypeFilter.EQUAL,
                        DataFormatTypeFilter.STRING, Optional.of(authCookieValue)));

                List<Map<String, Object>> sessions = this.sessionService.getAll(sessionDataFilters,
                        Optional.of(List.of()), Optional.of(List.of()), QueryMode.SPECIFIC);

                if (sessions.size() == 0) {
                    throw new HttpException("Unauthorized", HttpStatus.UNAUTHORIZED);
                }

                Session activeSession = objectMapper.convertValue(sessions.get(0), new TypeReference<Session>() {

                });

                if (!activeSession.getIpAddress().equals(userAgentHelper.getClientIp(request))) {
                    logger.error("Error: Ip is not matched");
                    throw new HttpException("Unauthorized", HttpStatus.UNAUTHORIZED);
                }

                if (activeSession.getAuthTokenExpiry()
                        .isBefore(LocalDateTime.now().atZone(ZoneOffset.of("+07:00")).toLocalDateTime())) {
                    throw new HttpException(MessageHelper.AUTH_TOKEN_EXPIRED, HttpStatus.UNAUTHORIZED);
                }

                if (!(request.getRequestURI().contains("/v1/auth/logout")
                        || request.getRequestURI().contains("/v1/auth/reset-password"))) {
                    if (activeSession.getUser().getIsResetPassword()) {
                        response.setHeader("X-status", "resetPassword");
                        throw new HttpException(MessageHelper.ACCOUNT_NEEDS_TO_BE_RESET, HttpStatus.FORBIDDEN);
                    }
                    if (!activeSession.getUser().getIsActive()) {
                        response.setHeader("X-status", "unactivated");
                        throw new HttpException(MessageHelper.ACCOUNT_UNACTIVATED, HttpStatus.FORBIDDEN);
                    }
                    if (activeSession.getUser().getIsDeleted()) {
                        throw new HttpException(MessageHelper.ACCOUNT_DISABLED, HttpStatus.FORBIDDEN);
                    }
                }

                List<String> roleExists = activeSession.getUser().getRoles().stream()
                        .map(v -> v.getName() != null ? v.getName().toUpperCase() : "").toList();

                if (authCookieValue.equals(activeSession.getAuthToken())) {
                    if (requiredRoles.size() > 0) {

                        if (!roleExists.stream()
                                .anyMatch(role -> requiredRoles.contains(role))) {
                            throw new HttpException("Forbidden", HttpStatus.FORBIDDEN);
                        }

                    }

                    request.setAttribute("userId", activeSession.getUserId());
                    request.setAttribute("activeSession", activeSession);

                    return true;
                } else {
                    throw new HttpException("Unauthorized", HttpStatus.UNAUTHORIZED);
                }

            } else {
                throw new HttpException("Unauthorized", HttpStatus.UNAUTHORIZED);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }
}
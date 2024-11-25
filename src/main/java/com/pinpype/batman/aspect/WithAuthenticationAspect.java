package com.pinpype.batman.aspect;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.helpers.query.SeperatorFilter;
import com.pinpype.batman.models.Session;
import com.pinpype.batman.models.SubscriptionTracking;
import com.pinpype.batman.services.SessionService;
import com.pinpype.batman.services.SubscriptionTrackingService;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Aspect
@Component
public class WithAuthenticationAspect {

    @Autowired
    private HikariConnector hikariConnector;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private SubscriptionTrackingService subscriptionTrackingService;

    @Autowired
    private HttpServletRequest request;

    @Autowired
    private HttpServletResponse response;

    @Autowired
    private ObjectMapper objectMapper;

    @Before("@within(withAuthentication) || @annotation(withAuthentication)")
    public Boolean authenticate(WithAuthentication withAuthentication) throws Exception {
        try {
            List<String> requiredRoles = new ArrayList<String>(Arrays.asList(withAuthentication.roles()));
            String authHeader = request.getHeader("Authorization");
            final Cookie[] cookies = request.getCookies();
            return isAuthenticated(authHeader, cookies, requiredRoles, withAuthentication.isCheckedPlan());
        } catch (Exception e) {
            throw e;
        }
    }

    public Boolean isAuthenticated(String authHeader, Cookie[] cookies, List<String> requiredRoles,
            boolean isCheckedPlan) throws Exception {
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
        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            if (authCookieValue != null) {

                List<DataFilter> sessionDataFilters = new ArrayList<DataFilter>();

                sessionDataFilters.add(new DataFilter("f2", "s.auth_token", DataTypeFilter.FILTER,
                        DataOperatorTypeFilter.EQUAL,
                        DataFormatTypeFilter.STRING, Optional.of(authCookieValue)));

                sessionDataFilters.add(new DataFilter("check_is_deleted", "s.is_deleted", DataTypeFilter.FILTER,
                        DataOperatorTypeFilter.EQUAL,
                        DataFormatTypeFilter.BOOLEAN, Optional.of(false)));

                List<Map<String, Object>> sessions = this.sessionService.getAll(connection, sessionDataFilters,
                        Optional.of(List.of()), Optional.of(List.of()));

                if (sessions.size() == 0) {
                    throw new HttpException("Unauthorized", HttpStatus.UNAUTHORIZED);
                }
                Session activeSession = objectMapper.convertValue(sessions.get(0), new TypeReference<Session>() {

                });

                if (activeSession.getAuthTokenExpiry()
                        .isBefore(LocalDateTime.now().atZone(ZoneOffset.UTC).toLocalDateTime())) {
                    throw new HttpException(MessageHelper.AUTH_TOKEN_EXPIRED, HttpStatus.UNAUTHORIZED);
                }

                if (!activeSession.getUser().getIsActive()) {
                    throw new HttpException(MessageHelper.ACCOUNT_UNACTIVATED, HttpStatus.UNAUTHORIZED);
                }
                if (activeSession.getUser().getIsDeleted()) {
                    throw new HttpException(MessageHelper.ACCOUNT_DISABLED, HttpStatus.FORBIDDEN);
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
                    if (isCheckedPlan) {
                        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                        dataFilters.add(new DataFilter("feui", "st.user_id",
                                DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.NUMBER, Optional.of(activeSession.getUserId())));

                        List<Map<String, Object>> activeSubscriptionTrackings = this.subscriptionTrackingService.getAll(
                                connection,
                                dataFilters,
                                Optional.of(List.of()),
                                Optional.of(List.of()));

                        if (activeSubscriptionTrackings.size() == 0) {
                            throw new HttpException("You have to subscribe our plans!", HttpStatus.PAYMENT_REQUIRED);
                        }

                        SubscriptionTracking activeSubscriptionTracking = objectMapper.convertValue(
                                activeSubscriptionTrackings.get(0), new TypeReference<SubscriptionTracking>() {

                                });

                        LocalDateTime now = LocalDateTime.now();

                        if (!(now.isAfter(activeSubscriptionTracking.getStartDate())
                                && now.isBefore(activeSubscriptionTracking.getEndDate()))) {
                            throw new HttpException("Your plan has expired!", HttpStatus.PAYMENT_REQUIRED);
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
            if (connection != null) {
                try {
                    connection.rollback();
                    throw e;
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                    throw e;
                }
            }
            e.printStackTrace();
            throw e;
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }

    }
}
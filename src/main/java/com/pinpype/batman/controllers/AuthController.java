package com.pinpype.batman.controllers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinpype.batman.aspect.WithAuthentication;
import com.pinpype.batman.builders.ResponseBuilder;
import com.pinpype.batman.configs.AppPropertiesConfig;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateSessionDto;
import com.pinpype.batman.dto.CreateUserDto;
import com.pinpype.batman.dto.LoginDto;
import com.pinpype.batman.dto.RegisterUserDto;
import com.pinpype.batman.dto.UpdateSessionDto;
import com.pinpype.batman.dto.UpdateUserDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.CookieHelper;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.UserAgentHelper;
import com.pinpype.batman.helpers.generator.TokenGenerator;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.models.Session;
import com.pinpype.batman.models.User;
import com.pinpype.batman.models.projectors.CheckPointProjector;
import com.pinpype.batman.services.SessionService;
import com.pinpype.batman.services.UserService;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}/auth")
@Validated
public class AuthController {

    @Autowired
    private HikariConnector hikariConnector;

    @Autowired
    private UserService userService;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private AppPropertiesConfig appPropertiesConfig;

    @Autowired
    private UserAgentHelper userAgentHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CookieHelper cookieHelper;

    @GetMapping("/checkpoint")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> reachCheckPoint(HttpServletRequest request,
            HttpServletResponse response) {
        try {
            Session draftSession = request.getAttribute("activeSession") != null
                    ? Optional.of((Session) request.getAttribute("activeSession")).get()
                    : new Session();

            CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                    new TypeReference<CheckPointProjector>() {
                    });

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setData(activeSession)
                    .setStatus(HttpStatus.OK)
                    .getResponse());
        } catch (Exception e) {
            throw e;
        }

    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginDto inputDto, HttpServletRequest request,
            HttpServletResponse response)
            throws Exception {
        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            connection.setAutoCommit(false);

            List<DataFilter> userDataFilter = new ArrayList<DataFilter>();

            userDataFilter.add(new DataFilter("f1", "u.username", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.EQUAL,
                    DataFormatTypeFilter.STRING, Optional.of(inputDto.getUsername())));

            User activeUser = new User();

            List<Map<String, Object>> users = this.userService.getAll(connection, userDataFilter,
                    Optional.of(List.of()), Optional.of(List.of()));

            if (users.size() > 0) {
                activeUser = (User) objectMapper.convertValue(users.get(0),
                        new TypeReference<User>() {
                        });
            }

            if (users.size() == 0) {
                throw new HttpException("Username not found`", HttpStatus.NOT_FOUND);
            }

            if (!this.userService.passwordEncoder().matches(inputDto.getPassword(), activeUser.getPassword())) {
                throw new HttpException("Password is invalid`", HttpStatus.UNAUTHORIZED);
            }

            String newAuthCookieValue = cookieHelper
                    .generateToken(appPropertiesConfig.getSecretKeyAuthToken() + inputDto.getUsername());

            Cookie authCookie = new Cookie("auth", newAuthCookieValue);

            String newRefreshCookieValue = cookieHelper
                    .generateToken(appPropertiesConfig.getSecretKeyAuthToken() + inputDto.getUsername());

            Cookie refreshCookie = new Cookie("refresh", newRefreshCookieValue);

            String userAgent = userAgentHelper.getUserAgent(request);
            String clientIp = userAgentHelper.getClientIp(request);

            List<DataFilter> sessionDataFilter = new ArrayList<DataFilter>();

            sessionDataFilter.add(new DataFilter("f1", "s.user_id", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.EQUAL,
                    DataFormatTypeFilter.STRING, Optional.of(activeUser.getId())));

            sessionDataFilter.add(new DataFilter("f2", "s.user_agent", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.EQUAL,
                    DataFormatTypeFilter.STRING, Optional.of(userAgent)));

            sessionDataFilter.add(new DataFilter("f3", "s.ip_address", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.EQUAL,
                    DataFormatTypeFilter.STRING, Optional.of(clientIp)));

            List<Map<String, Object>> sessions = this.sessionService.getAll(connection, sessionDataFilter,
                    Optional.of(List.of()), Optional.of(List.of()));

            String authTokenExpiry = DateTimeFormatter.ofPattern(DateHelper.DATE_TIME)
                    .format(OffsetDateTime.now(ZoneOffset.UTC).plusSeconds(24 * 60 * 60));

            String refreshTokenExpiry = DateTimeFormatter.ofPattern(DateHelper.DATE_TIME)
                    .format(OffsetDateTime.now(ZoneOffset.UTC).plusSeconds(30 * 24 * 60 * 60));

            if (sessions.size() > 0) {
                Session activeSession = objectMapper.convertValue(sessions.get(0), new TypeReference<Session>() {
                });
                UpdateSessionDto updateSessionDto = new UpdateSessionDto();
                updateSessionDto.setAuthToken(newAuthCookieValue);
                updateSessionDto.setAuthTokenExpiry(authTokenExpiry);
                updateSessionDto.setRefreshToken(newRefreshCookieValue);
                updateSessionDto.setRefreshTokenExpiry(refreshTokenExpiry);
                this.sessionService.updateOne(connection, activeSession.getId(), updateSessionDto);
            } else {
                CreateSessionDto createSessionDto = new CreateSessionDto();
                createSessionDto.setAuthToken(newAuthCookieValue);
                createSessionDto.setAuthTokenExpiry(authTokenExpiry);
                createSessionDto.setRefreshToken(newRefreshCookieValue);
                createSessionDto.setRefreshTokenExpiry(refreshTokenExpiry);
                createSessionDto.setUserAgent(userAgent);
                createSessionDto.setIpAddress(clientIp);
                createSessionDto.setUserId(activeUser.getId());
                this.sessionService.createOne(connection, createSessionDto);
            }

            UpdateUserDto updateUserDto = new UpdateUserDto();
            updateUserDto.setLastLogin(DateTimeFormatter.ofPattern(DateHelper.DATE_TIME)
                    .format(OffsetDateTime.now(ZoneOffset.UTC)));

            this.userService.updateOne(connection, activeUser.getId(), updateUserDto);

            connection.commit();

            authCookie.setPath("/");
            authCookie.setMaxAge(24 * 60 * 60);
            authCookie.setHttpOnly(true);
            response.addCookie(authCookie);

            refreshCookie.setPath("/v1/auth/refresh");
            refreshCookie.setMaxAge(30 * 24 * 60 * 60);
            refreshCookie.setHttpOnly(true);
            response.addCookie(refreshCookie);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("auth_token", newAuthCookieValue);
            data.put("refresh_token", newRefreshCookieValue);

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage("Login successful!")
                    .setData(data)
                    .getResponse());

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

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerOne(HttpServletRequest request, HttpServletResponse response,
            @Valid @RequestBody RegisterUserDto registerUserOne) throws Exception {
        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            CreateUserDto createUserDto = new CreateUserDto();
            createUserDto.setUsername(registerUserOne.getUsername());
            createUserDto.setEmail(registerUserOne.getEmail());
            createUserDto.setPassword(registerUserOne.getPassword());

            this.userService.createOne(connection, createUserDto);

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage("Registered sucessfully!")
                    .getResponse());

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

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshToken(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        final Cookie[] cookies = request.getCookies();
        String refreshCookieValue = null;
        Boolean isValidRefreshToken = false;

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("refresh")) {
                    refreshCookieValue = cookie.getValue();

                    HikariDataSource dataSource = hikariConnector.connect();
                    Connection connection = null;
                    try {
                        connection = dataSource.getConnection();
                        connection.setAutoCommit(false);
                        List<DataFilter> sessionDataFilters = new ArrayList<DataFilter>();

                        sessionDataFilters.add(new DataFilter("f2", "s.refresh_token", DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of(refreshCookieValue)));

                        sessionDataFilters.add(new DataFilter("check_is_deleted", "s.is_deleted", DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.BOOLEAN, Optional.of(false)));

                        List<Map<String, Object>> sessions = this.sessionService.getAll(connection, sessionDataFilters,
                                Optional.of(List.of()), Optional.of(List.of()));

                        if (sessions.size() == 0) {
                            throw new HttpException("Unauthorized", HttpStatus.UNAUTHORIZED);
                        }

                        Session activeSession = objectMapper.convertValue(sessions.get(0),
                                new TypeReference<Session>() {
                                });

                        isValidRefreshToken = activeSession.getRefreshToken().equals(refreshCookieValue);

                        if (activeSession.getRefreshTokenExpiry()
                                .isBefore(LocalDateTime.now().atZone(ZoneOffset.UTC).toLocalDateTime())) {
                            throw new HttpException(MessageHelper.REFRESH_TOKEN_EXPIRED, HttpStatus.UNAUTHORIZED);
                        }

                        if (refreshCookieValue != null && isValidRefreshToken) {

                            String newAuthCookieValue = cookieHelper.generateToken(
                                    appPropertiesConfig.getSecretKeyAuthToken()
                                            + activeSession.getUser().getUsername());

                            String authTokenExpiry = DateTimeFormatter.ofPattern(DateHelper.DATE_TIME)
                                    .format(LocalDateTime.now(ZoneOffset.UTC).plusSeconds(24 * 60 * 60));

                            UpdateSessionDto updateSessionDto = new UpdateSessionDto();
                            updateSessionDto.setAuthToken(newAuthCookieValue);
                            updateSessionDto.setAuthTokenExpiry(authTokenExpiry);
                            this.sessionService.updateOne(connection, activeSession.getId(), updateSessionDto);

                            connection.commit();

                            Cookie authCookie = new Cookie("auth", newAuthCookieValue);
                            authCookie.setPath("/");
                            authCookie.setMaxAge(24 * 60 * 60);
                            authCookie.setHttpOnly(true);
                            response.addCookie(authCookie);

                            Map<String, Object> data = new LinkedHashMap<>();
                            data.put("auth_token", newAuthCookieValue);

                            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                    .setTimestamp()
                                    .setMethod(request.getMethod())
                                    .setPath(request.getRequestURI())
                                    .setStatus(HttpStatus.OK)
                                    .setMessage("Refreshed auth token successfully")
                                    .setData(data)
                                    .getResponse());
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
        }

        throw new HttpException("Unauthorized", HttpStatus.UNAUTHORIZED);

    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpServletRequest request, HttpServletResponse response)
            throws Exception {

        final Cookie[] cookies = request.getCookies();
        String authCookieValue = null;
        String authHeader = request.getHeader("Authorization");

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

            String sql = "DELETE FROM sessions WHERE auth_token = ?";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setObject(1, authCookieValue);
                ps.executeUpdate();

            } catch (Exception e) {
                throw e;
            }

            Cookie authCookie = new Cookie("auth", null);
            authCookie.setPath("/");
            authCookie.setMaxAge(0);
            response.addCookie(authCookie);

            Cookie refreshCookie = new Cookie("refresh", null);
            refreshCookie.setPath("/v1/auth/refresh");
            refreshCookie.setMaxAge(0);
            response.addCookie(refreshCookie);

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage("Logout successful!")
                    .getResponse());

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
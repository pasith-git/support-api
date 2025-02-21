package com.bp.billWeb.controllers;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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
import org.springframework.web.client.RestTemplate;

import com.bp.billWeb.builders.QueryBuilder;
import com.bp.billWeb.builders.ResponseBuilder;
import com.bp.billWeb.configs.AppPropertiesConfig;
import com.bp.billWeb.configs.BillWebPropertiesConfig;
import com.bp.billWeb.configs.BpiPropertiesConfig;
import com.bp.billWeb.configs.BrPropertiesConfig;
import com.bp.billWeb.dto.CreateSessionDto;
import com.bp.billWeb.dto.CreateUserDto;
import com.bp.billWeb.dto.LoginDto;
import com.bp.billWeb.dto.RegisterUserDto;
import com.bp.billWeb.dto.ResetPasswordDto;
import com.bp.billWeb.dto.UpdateSessionDto;
import com.bp.billWeb.dto.UpdateUserDto;
import com.bp.billWeb.dto.billPayInternal.GetUserInfoDto;
import com.bp.billWeb.exceptions.HttpException;
import com.bp.billWeb.filter.WithAuthentication;
import com.bp.billWeb.helpers.CookieHelper;
import com.bp.billWeb.helpers.DateHelper;
import com.bp.billWeb.helpers.MessageHelper;
import com.bp.billWeb.helpers.UserAgentHelper;
import com.bp.billWeb.helpers.query.DataFilter;
import com.bp.billWeb.helpers.query.DataFormatTypeFilter;
import com.bp.billWeb.helpers.query.DataOperatorTypeFilter;
import com.bp.billWeb.helpers.query.DataTypeFilter;
import com.bp.billWeb.models.QueryMode;
import com.bp.billWeb.models.Session;
import com.bp.billWeb.models.User;
import com.bp.billWeb.models.billPay.GetUserInfoResponse;
import com.bp.billWeb.models.projectors.CheckPointProjector;
import com.bp.billWeb.services.BillPayInternalService;
import com.bp.billWeb.services.BillRegisterService;
import com.bp.billWeb.services.SessionService;
import com.bp.billWeb.services.UserService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@RestController
@RequestMapping("${api-prefix}/auth")
@Validated
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private AppPropertiesConfig appPropertiesConfig;

    @Autowired
    private UserAgentHelper userAgentHelper;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private BrPropertiesConfig brPropertiesConfig;

    @Autowired
    private BpiPropertiesConfig bpiPropertiesConfig;

    @Autowired
    private BillWebPropertiesConfig billWebPropertiesConfig;

    @Autowired
    private BillRegisterService billRegisterService;

    @Autowired
    private BillPayInternalService billPayInternalService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CookieHelper cookieHelper;

    private static final Logger logger = LogManager.getLogger(AuthController.class);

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

    @PostMapping("/reset-password")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> resetPassword(@Valid @RequestBody ResetPasswordDto inputDto,
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {
        try {
            Session draftSession = request.getAttribute("activeSession") != null
                    ? Optional.of((Session) request.getAttribute("activeSession")).get()
                    : new Session();

            CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                    new TypeReference<CheckPointProjector>() {
                    });

            UpdateUserDto updateUserDto = new UpdateUserDto();

            updateUserDto.setPassword(inputDto.getPassword());
            updateUserDto.setIsResetPassword(false);

            this.userService.updateOne(activeSession.getUserId(), updateUserDto);

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setMessage("Reset password successfully!")
                    .setStatus(HttpStatus.OK)
                    .getResponse());
        } catch (Exception e) {
            throw e;
        }

    }

    @PostMapping("/login/ibs")
    public ResponseEntity<Map<String, Object>> loginIbs(@Valid @RequestBody LoginDto inputDto,
            HttpServletRequest request,
            HttpServletResponse response)
            throws Exception {
        try {

            List<DataFilter> userDataFilter = new ArrayList<DataFilter>();

            GetUserInfoDto getUserInfoDto = new GetUserInfoDto();
            getUserInfoDto.setExSource("COUNTER");
            getUserInfoDto.setXRef(String.format("BILLINQPRO", System.currentTimeMillis()));
            getUserInfoDto.setUserID(inputDto.getUsername());

            GetUserInfoResponse getUserInfoResponse = new GetUserInfoResponse();
            try {
                getUserInfoResponse = this.billPayInternalService.executeGetUserInfo(bpiPropertiesConfig.getBpiToken(),
                        getUserInfoDto);
            } catch (Exception e) {
                return this.login(inputDto, request, response);
            }

            String ibsUserId = (String) getUserInfoResponse.getData().get("userID");
            String ibsUserLevel = (String) getUserInfoResponse.getData().get("ibsUserLevel");
            String ibsUserStatus = (String) getUserInfoResponse.getData().get("ibsUserStatus");
            String ibsStaffNameLa = (String) getUserInfoResponse.getData().get("staffNameLa");
            String ibsDeptID = (String) getUserInfoResponse.getData().get("ibsDeptID");

            String currentDateStr = DateTimeFormatter.ofPattern(DateHelper.DATE_TIME)
                    .format(OffsetDateTime.now(ZoneOffset.of("+07:00")));

            if (!ibsUserStatus.equals("N")) {
                throw new HttpException("User is not normal`", HttpStatus.UNAUTHORIZED);
            }

            userDataFilter.add(new DataFilter("f1", "u.username", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.EQUAL,
                    DataFormatTypeFilter.STRING, Optional.of(inputDto.getUsername())));

            userDataFilter.add(new DataFilter("check_is_not_deleted", "u.is_deleted",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.EQUAL,
                    DataFormatTypeFilter.BOOLEAN, Optional.of(false)));

            User activeUser = new User();

            List<Map<String, Object>> users = this.userService.getAll(userDataFilter,
                    Optional.of(List.of()), Optional.of(List.of()), QueryMode.ALL);

            if (users.size() > 0) {
                activeUser = (User) objectMapper.convertValue(users.get(0),
                        new TypeReference<User>() {
                        });

                if (!this.userService.passwordEncoder().matches(inputDto.getPassword(),
                        activeUser.getPassword())) {
                    throw new HttpException("Password is invalid`", HttpStatus.UNAUTHORIZED);
                }

                UpdateUserDto updateUserDto = new UpdateUserDto();

                updateUserDto.setUserId(ibsUserId);
                updateUserDto.setUserLevel(ibsUserLevel);
                updateUserDto.setUserStatus(ibsUserStatus);
                updateUserDto.setLastLogin(currentDateStr);
                updateUserDto.setFullname(ibsStaffNameLa);
                updateUserDto.setDepartmentNo(ibsDeptID);

                this.userService.updateOne(activeUser.getId(), updateUserDto);

            } else {
                if (!inputDto.getPassword().equals(this.billWebPropertiesConfig.getBwDefaultPassword())) {
                    throw new HttpException("Password is invalid`", HttpStatus.UNAUTHORIZED);
                }

                CreateUserDto createUserDto = new CreateUserDto();

                createUserDto.setUserId(ibsUserId);
                createUserDto.setUsername(ibsUserId);
                createUserDto.setUserLevel(ibsUserLevel);
                createUserDto.setUserStatus(ibsUserStatus);
                createUserDto.setIsActive(false);
                createUserDto.setIsDeleted(false);
                createUserDto.setPassword(inputDto.getPassword());
                createUserDto.setDepartmentNo(ibsDeptID);
                createUserDto.setLastLogin(currentDateStr);
                createUserDto.setFullname(ibsStaffNameLa);

                activeUser = (User) objectMapper.convertValue(this.userService.createOne(createUserDto),
                        new TypeReference<User>() {
                        });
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

            List<Map<String, Object>> sessions = this.sessionService.getAll(sessionDataFilter,
                    Optional.of(List.of()), Optional.of(List.of()), QueryMode.ALL);

            String authTokenExpiry = DateTimeFormatter.ofPattern(DateHelper.DATE_TIME)
                    .format(OffsetDateTime.now(ZoneOffset.of("+07:00")).plusSeconds(24 * 60 * 60));

            String refreshTokenExpiry = DateTimeFormatter.ofPattern(DateHelper.DATE_TIME)
                    .format(OffsetDateTime.now(ZoneOffset.of("+07:00")).plusSeconds(30 * 24 * 60 * 60));

            if (sessions.size() > 0) {
                Session activeSession = objectMapper.convertValue(sessions.get(0), new TypeReference<Session>() {
                });
                UpdateSessionDto updateSessionDto = new UpdateSessionDto();
                updateSessionDto.setAuthToken(newAuthCookieValue);
                updateSessionDto.setAuthTokenExpiry(authTokenExpiry);
                updateSessionDto.setRefreshToken(newRefreshCookieValue);
                updateSessionDto.setRefreshTokenExpiry(refreshTokenExpiry);
                updateSessionDto.setIsDeleted(false);
                this.sessionService.updateOne(activeSession.getId(), updateSessionDto);
            } else {
                CreateSessionDto createSessionDto = new CreateSessionDto();
                createSessionDto.setAuthToken(newAuthCookieValue);
                createSessionDto.setAuthTokenExpiry(authTokenExpiry);
                createSessionDto.setRefreshToken(newRefreshCookieValue);
                createSessionDto.setRefreshTokenExpiry(refreshTokenExpiry);
                createSessionDto.setUserAgent(userAgent);
                createSessionDto.setIpAddress(clientIp);
                createSessionDto.setUserId(activeUser.getId());
                this.sessionService.createOne(createSessionDto);
            }

            UpdateUserDto updateUserDto = new UpdateUserDto();
            updateUserDto.setLastLogin(DateTimeFormatter.ofPattern(DateHelper.DATE_TIME)
                    .format(OffsetDateTime.now(ZoneOffset.of("+07:00"))));

            this.userService.updateOne(activeUser.getId(), updateUserDto);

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
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginDto inputDto, HttpServletRequest request,
            HttpServletResponse response)
            throws Exception {
        try {

            List<DataFilter> userDataFilter = new ArrayList<DataFilter>();

            userDataFilter.add(new DataFilter("f1", "u.username", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.EQUAL,
                    DataFormatTypeFilter.STRING, Optional.of(inputDto.getUsername())));

            User activeUser = new User();

            List<Map<String, Object>> users = this.userService.getAll(userDataFilter,
                    Optional.of(List.of()), Optional.of(List.of()), QueryMode.SPECIFIC);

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

            List<Map<String, Object>> sessions = this.sessionService.getAll(sessionDataFilter,
                    Optional.of(List.of()), Optional.of(List.of()), QueryMode.ALL);

            String authTokenExpiry = DateTimeFormatter.ofPattern(DateHelper.DATE_TIME)
                    .format(OffsetDateTime.now(ZoneOffset.of("+07:00")).plusSeconds(24 * 60 * 60));

            String refreshTokenExpiry = DateTimeFormatter.ofPattern(DateHelper.DATE_TIME)
                    .format(OffsetDateTime.now(ZoneOffset.of("+07:00")).plusSeconds(30 * 24 * 60 * 60));

            if (sessions.size() > 0) {
                Session activeSession = objectMapper.convertValue(sessions.get(0), new TypeReference<Session>() {
                });
                UpdateSessionDto updateSessionDto = new UpdateSessionDto();
                updateSessionDto.setAuthToken(newAuthCookieValue);
                updateSessionDto.setAuthTokenExpiry(authTokenExpiry);
                updateSessionDto.setRefreshToken(newRefreshCookieValue);
                updateSessionDto.setRefreshTokenExpiry(refreshTokenExpiry);
                updateSessionDto.setIsDeleted(false);
                this.sessionService.updateOne(activeSession.getId(), updateSessionDto);
            } else {
                CreateSessionDto createSessionDto = new CreateSessionDto();
                createSessionDto.setAuthToken(newAuthCookieValue);
                createSessionDto.setAuthTokenExpiry(authTokenExpiry);
                createSessionDto.setRefreshToken(newRefreshCookieValue);
                createSessionDto.setRefreshTokenExpiry(refreshTokenExpiry);
                createSessionDto.setUserAgent(userAgent);
                createSessionDto.setIpAddress(clientIp);
                createSessionDto.setUserId(activeUser.getId());
                this.sessionService.createOne(createSessionDto);
            }

            UpdateUserDto updateUserDto = new UpdateUserDto();
            updateUserDto.setLastLogin(DateTimeFormatter.ofPattern(DateHelper.DATE_TIME)
                    .format(OffsetDateTime.now(ZoneOffset.of("+07:00"))));

            this.userService.updateOne(activeUser.getId(), updateUserDto);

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
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }

    @PostMapping("/register")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> registerOne(HttpServletRequest request, HttpServletResponse response,
            @Valid @RequestBody RegisterUserDto inputDto) throws Exception {
        try {
            CreateUserDto createUserDto = new CreateUserDto();
            createUserDto.setUsername(inputDto.getUsername());
            createUserDto.setEmail(inputDto.getEmail());
            createUserDto.setPassword(inputDto.getPassword());

            this.userService.createOne(createUserDto);

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage("Registered sucessfully!")
                    .getResponse());

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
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

                    try {
                        List<DataFilter> sessionDataFilters = new ArrayList<DataFilter>();

                        sessionDataFilters.add(new DataFilter("f2", "s.refresh_token", DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING,
                                Optional.of(refreshCookieValue)));

                        List<Map<String, Object>> sessions = this.sessionService.getAll(sessionDataFilters,
                                Optional.of(List.of()), Optional.of(List.of()), QueryMode.SPECIFIC);

                        if (sessions.size() == 0) {
                            throw new HttpException("Unauthorized", HttpStatus.UNAUTHORIZED);
                        }

                        Session activeSession = objectMapper.convertValue(sessions.get(0),
                                new TypeReference<Session>() {
                                });

                        isValidRefreshToken = activeSession.getRefreshToken().equals(refreshCookieValue);

                        if (activeSession.getRefreshTokenExpiry()
                                .isBefore(LocalDateTime.now().atZone(ZoneOffset.of("+07:00")).toLocalDateTime())) {
                            throw new HttpException(MessageHelper.REFRESH_TOKEN_EXPIRED, HttpStatus.UNAUTHORIZED);
                        }

                        if (refreshCookieValue != null && isValidRefreshToken) {

                            String newAuthCookieValue = cookieHelper.generateToken(
                                    appPropertiesConfig.getSecretKeyAuthToken()
                                            + activeSession.getUser().getUsername());

                            String authTokenExpiry = DateTimeFormatter.ofPattern(DateHelper.DATE_TIME)
                                    .format(LocalDateTime.now(ZoneOffset.of("+07:00")).plusSeconds(24 * 60 * 60));

                            UpdateSessionDto updateSessionDto = new UpdateSessionDto();
                            updateSessionDto.setAuthToken(newAuthCookieValue);
                            updateSessionDto.setAuthTokenExpiry(authTokenExpiry);
                            this.sessionService.updateOne(activeSession.getId(), updateSessionDto);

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
                        e.printStackTrace();
                        throw e;
                    } finally {
                        ;
                    }

                }
            }
        }

        throw new HttpException("Unauthorized", HttpStatus.UNAUTHORIZED);

    }

    @PostMapping("/logout")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> logout(HttpServletRequest request, HttpServletResponse response)
            throws Exception {

        Session draftSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                new TypeReference<CheckPointProjector>() {
                });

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

        try {

            Cookie authCookie = new Cookie("auth", null);
            authCookie.setPath("/");
            authCookie.setMaxAge(0);
            response.addCookie(authCookie);

            Cookie refreshCookie = new Cookie("refresh", null);
            refreshCookie.setPath("/v1/auth/refresh");
            refreshCookie.setMaxAge(0);
            response.addCookie(refreshCookie);

            this.sessionService.deleteMany(List.of(activeSession.getId()));

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage("Logout successful!")
                    .getResponse());

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }

}
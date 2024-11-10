package com.pinpype.batman.controllers;

import java.security.NoSuchAlgorithmException;
import java.security.Permission;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pinpype.batman.aspect.WithAuthentication;
import com.pinpype.batman.builders.ResponseBuilder;
import com.pinpype.batman.configs.AppPropertiesConfig;
import com.pinpype.batman.dto.CreateSessionDto;
import com.pinpype.batman.dto.CreateUserDto;
import com.pinpype.batman.dto.LoginDto;
import com.pinpype.batman.dto.RegisterUserDto;
import com.pinpype.batman.dto.UpdateSessionDto;
import com.pinpype.batman.dto.UpdateUserDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.UserAgent;
import com.pinpype.batman.helpers.generator.TokenGenerator;
import com.pinpype.batman.models.Role;
import com.pinpype.batman.models.Session;
import com.pinpype.batman.models.User;
import com.pinpype.batman.services.SessionService;
import com.pinpype.batman.services.UserService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}/auth")
@Validated
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private TokenGenerator token;

    @Autowired
    private AppPropertiesConfig appProperties;

    @Autowired
    private UserAgent userAgent;

    @GetMapping("/checkpoint")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> reachCheckPoint(HttpServletRequest request,
            HttpServletResponse response) {
        Session activeSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        Map<String, Object> activeUser = activeSession.getUser().getDynamicProperties();
        /* Set<Map<String, Object>> activeRoles = activeSession.getUser().getRoles().stream()
                .map(v -> v.getDynamicProperties().entrySet().stream()
                        .filter(entry -> "id".equals(entry.getKey()) || "name".equals(entry.getKey()))
                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)))
                .collect(Collectors.toSet()); */
        activeUser.put("roles",
                activeSession.getUser().getRoleNames());
        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                .setMethod(request.getMethod())
                .setPath(request.getRequestURI())
                .setStatus(HttpStatus.OK)
                .setData(activeUser)
                .setMessage("Check point is here!")
                .getResponse());
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginDto loginDto, HttpServletRequest request,
            HttpServletResponse response)
            throws Exception {
        User activeUser = this.userService.getByUsername(loginDto.getUsername());

        if (activeUser.getId() == null) {
            throw new HttpException("User not found", HttpStatus.NOT_FOUND);
        }

        if (!activeUser.getIsActive()) {
            throw new HttpException(MessageHelper.ACCOUNT_UNACTIVATED, HttpStatus.UNAUTHORIZED);
        }
        if (activeUser.getIsDeleted()) {
            throw new HttpException(MessageHelper.ACCOUNT_DISABLED, HttpStatus.UNAUTHORIZED);
        }

        if (!this.userService.passwordEncoder().matches(loginDto.getPassword(), activeUser.getPassword())) {
            throw new HttpException("Password not match", HttpStatus.NOT_FOUND);
        }

        String authTokenValue = token
                .generateToken(appProperties.getSecretKeyAuthToken()) + "_" + activeUser.getId();

        Cookie authTokenCookie = new Cookie("auth", authTokenValue);

        String refreshTokenValue = token
                .generateToken(appProperties.getSecretKeyAuthToken()) + "_" + activeUser.getId();

        Cookie refreshTokenCookie = new Cookie("refresh", refreshTokenValue);

        String clientIpAddress = userAgent.getClientIpAddress(request);
        String userAgentName = userAgent.getClientName(request);

        Session activeSession = this.sessionService.getByUserAgent(activeUser.getId(), clientIpAddress, userAgentName);

        if (activeSession.getId() != null) {
            UpdateSessionDto updateSessionDto = new UpdateSessionDto();
            updateSessionDto.setAuthToken(authTokenValue);
            updateSessionDto.setAuthTokenExpiry(OffsetDateTime.now(ZoneOffset.UTC).plusSeconds(24 * 60 * 60));
            updateSessionDto.setRefreshToken(refreshTokenValue);
            updateSessionDto.setRefreshTokenExpiry(OffsetDateTime.now(ZoneOffset.UTC).plusSeconds(30 * 24 * 60 * 60));

            this.sessionService.updateOne(activeSession.getId(), updateSessionDto);
        } else {
            CreateSessionDto createSessionDto = new CreateSessionDto();
            createSessionDto.setAuthToken(authTokenValue);
            createSessionDto.setAuthTokenExpiry(OffsetDateTime.now(ZoneOffset.UTC).plusSeconds(24 * 60 * 60));
            createSessionDto.setRefreshToken(refreshTokenValue);
            createSessionDto.setRefreshTokenExpiry(OffsetDateTime.now(ZoneOffset.UTC).plusSeconds(30 * 24 * 60 * 60));
            createSessionDto.setIpAddress(clientIpAddress);
            createSessionDto.setUserAgent(userAgentName);
            createSessionDto.setUserId(activeUser.getId());
            System.out.println(createSessionDto);

            this.sessionService.createOne(createSessionDto);
        }

        authTokenCookie.setPath("/");
        authTokenCookie.setMaxAge(24 * 60 * 60);
        authTokenCookie.setHttpOnly(true);
        response.addCookie(authTokenCookie);

        refreshTokenCookie.setPath("/v1/auth/refresh");
        refreshTokenCookie.setMaxAge(30 * 24 * 60 * 60);
        refreshTokenCookie.setHttpOnly(true);
        response.addCookie(refreshTokenCookie);

        UpdateUserDto updateUserDto = new UpdateUserDto();
        updateUserDto.setLastLogin(OffsetDateTime.now(ZoneOffset.UTC));
        this.userService.updateOne(activeUser.getId(), updateUserDto);

        Map<String, Object> result = new HashMap<>();
        result.put("auth_token", authTokenValue);
        result.put("refresh_token", refreshTokenValue);

        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                .setMethod(request.getMethod())
                .setPath(request.getRequestURI())
                .setStatus(HttpStatus.OK)
                .setData(result)
                .setMessage("Login successful!")
                .getResponse());
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerOne(HttpServletRequest request, HttpServletResponse response,
            @Valid @RequestBody RegisterUserDto registerUserOne) throws Exception {

        CreateUserDto createUserDto = new CreateUserDto();
        createUserDto.setUsername(registerUserOne.getUsername());
        createUserDto.setEmail(registerUserOne.getEmail());
        createUserDto.setPassword(registerUserOne.getPassword());

        this.userService.createOne(createUserDto);

        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(request.getMethod())
                .setPath(request.getRequestURI())
                .setStatus(HttpStatus.OK)
                .setMessage("Registered sucessfully!")
                .getResponse());
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshToken(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        final Cookie[] cookies = request.getCookies();
        String refreshCookieValue = null;
        String authHeader = request.getHeader("X-Authorization-Refresh");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            refreshCookieValue = authHeader.substring(7);
        }

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("refresh")) {
                    refreshCookieValue = cookie.getValue();
                }
            }
        }

        if (refreshCookieValue == null) {
            throw new HttpException("Refresh token missing", HttpStatus.BAD_REQUEST);
        }

        Session activeSession = this.sessionService.getByRefreshToken(refreshCookieValue);

        if (activeSession.getId() == null) {
            throw new HttpException("Refresh token missing", HttpStatus.BAD_REQUEST);
        }

        String authTokenValue = token
                .generateToken(appProperties.getSecretKeyAuthToken()) + "_" + activeSession.getUserId();

        Cookie authTokenCookie = new Cookie("auth", authTokenValue);

        UpdateSessionDto updateSessionDto = new UpdateSessionDto();
        updateSessionDto.setAuthToken(authTokenValue);
        updateSessionDto.setAuthTokenExpiry(OffsetDateTime.now(ZoneOffset.UTC).plusSeconds(24 * 60 * 60));

        this.sessionService.updateByRefreshToken(refreshCookieValue, updateSessionDto);

        authTokenCookie.setPath("/");
        authTokenCookie.setMaxAge(24 * 60 * 60);
        authTokenCookie.setHttpOnly(true);
        response.addCookie(authTokenCookie);

        Map<String, Object> result = new HashMap<>();
        result.put("auth_token", authTokenValue);

        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                .setMethod(request.getMethod())
                .setPath(request.getRequestURI())
                .setStatus(HttpStatus.OK)
                .setData(result)
                .setMessage("Refresh token successful!")
                .getResponse());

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

        this.sessionService.deleteOneByAuthToken(authCookieValue);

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
    }

}
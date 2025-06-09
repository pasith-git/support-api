package com.bp.api.controllers;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bp.api.builders.ResponseBuilder;
import com.bp.api.dto.CreateNewTokenDto;
import com.bp.api.dto.LoginDto;
import com.bp.api.dto.externalUser.CreateExternalUserConfigDto;
import com.bp.api.dto.externalUser.CreateExternalUserDto;
import com.bp.api.exceptions.HttpException;
import com.bp.api.filter.WithAuthentication;
import com.bp.api.helpers.JwtHelper;
import com.bp.api.helpers.UserAgentHelper;
import com.bp.api.helpers.query.DataFilter;
import com.bp.api.helpers.query.DataFormatTypeFilter;
import com.bp.api.helpers.query.DataOperatorTypeFilter;
import com.bp.api.helpers.query.DataTypeFilter;
import com.bp.api.models.ExternalUser;
import com.bp.api.models.JwtPayload;
import com.bp.api.models.QueryMode;
import com.bp.api.models.projectors.AllowedIpProjector;
import com.bp.api.models.projectors.AllowedPayProjector;
import com.bp.api.services.AllowedService;
import com.bp.api.services.ExternalUserService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("${api-prefix}/auth")
@Validated
public class AuthController {

        @Autowired
        private UserAgentHelper userAgentHelper;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private ExternalUserService externalUserService;

        @Autowired
        private PasswordEncoder passwordEncoder;

        @Autowired
        private JwtHelper jwtHelper;

        @Autowired
        private HttpSession session;

        @Autowired
        private AllowedService allowedService;

        private static final Logger logger = LogManager.getLogger(AuthController.class);

        @GetMapping("/my-ip")
        public String getIpAddress(HttpServletRequest request) {
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                        ip = request.getRemoteAddr();
                } else {
                        ip = ip.split(",")[0];
                }
                return ip;
        }

        @GetMapping("/checkpoint")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> checkpoint(HttpServletRequest request,
                        HttpServletResponse response) throws Exception {

                try {
                        JwtPayload draftSession = request.getAttribute("activeSession") != null
                                        ? Optional.of((JwtPayload) request.getAttribute("activeSession")).get()
                                        : new JwtPayload();

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setData(draftSession)
                                        .setStatus(HttpStatus.OK)
                                        .getResponse());

                } catch (Exception e) {
                        throw e;
                }

        }

        @PostMapping("/login")
        public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginDto inputDto,
                        HttpServletRequest request,
                        HttpServletResponse response)
                        throws Exception {
                try {

                        List<DataFilter> userDataFilter = new ArrayList<DataFilter>();

                        userDataFilter.add(new DataFilter("f1", "eu.username", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING, Optional.of(inputDto.getUsername())));

                        ExternalUser activeUser = new ExternalUser();

                        List<Map<String, Object>> users = this.externalUserService.getAll(userDataFilter,
                                        Optional.of(List.of()), Optional.of(List.of()), QueryMode.SPECIFIC);

                        if (users.size() > 0) {
                                activeUser = objectMapper.convertValue(users.get(0),
                                                new TypeReference<ExternalUser>() {
                                                });
                        }

                        if (users.size() == 0) {
                                throw new HttpException("Username not found`", HttpStatus.NOT_FOUND);
                        }

                        if (!this.passwordEncoder.matches(inputDto.getPassword(),
                                        activeUser.getPwd())) {
                                throw new HttpException("Password is invalid`", HttpStatus.UNAUTHORIZED);
                        }

                        String userAgent = userAgentHelper.getUserAgent(request);
                        String clientIp = userAgentHelper.getClientIp(request);

                        String clientId = UUID.randomUUID().toString();

                        Map<String, Object> payload = Map.of("username", activeUser.getUsername(),
                                        "client_id", clientId,
                                        "role_id", activeUser.getRoleId(),
                                        "api_key", activeUser.getApiKey(),
                                        "ip_address", clientIp,
                                        "user_agent", userAgent);

                        session.setAttribute("client_id", clientId);

                        Map<String, Object> data = new LinkedHashMap<>();
                        data.put("auth_token", this.jwtHelper.generateToken(payload));
                        data.put("refresh_token",
                                        this.jwtHelper.generateToken(payload, JwtHelper.ONE_MONTH_EXPIRATION_TIME_MS));

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage("Login successful")
                                        .setData(data)
                                        .getResponse());

                } catch (Exception e) {
                        throw e;
                } finally {
                        ;
                }

        }

        @PostMapping("/register")
        public ResponseEntity<Map<String, Object>> registerOne(HttpServletRequest request, HttpServletResponse response,
                        @Valid @RequestBody CreateExternalUserDto inputDto) throws Exception {
                try {

                        inputDto.setRoleId(2L); // the default of role_id is 2

                        CreateExternalUserConfigDto createExternalUserConfigDto = new CreateExternalUserConfigDto();

                        createExternalUserConfigDto.setUsername(inputDto.getUsername());

                        this.externalUserService.createOne(inputDto);
                        this.externalUserService.createConfigOne(createExternalUserConfigDto);

                        if (inputDto.getProviders().size() > 0) {

                                inputDto.setProviders(inputDto.getProviders().stream()
                                                .map(provider -> {
                                                        provider.setCodInstId(inputDto.getUsername());
                                                        provider.setCompanyName(inputDto.getUsername());
                                                        return provider;
                                                }).toList());

                                this.externalUserService.createProviders(inputDto.getProviders());
                        }

                        if (inputDto.getAllowIps().size() > 0) {

                                inputDto.setAllowIps(inputDto.getAllowIps().stream()
                                                .map(allowIp -> {
                                                        allowIp.setExSource(inputDto.getUsername());
                                                        return allowIp;
                                                }).toList());

                                this.externalUserService.createAllowIps(inputDto.getAllowIps());
                        }

                        if (inputDto.getAllowPays().size() > 0) {
                                inputDto.setAllowPays(inputDto.getAllowPays().stream()
                                                .map(allowPay -> {
                                                        allowPay.setExSource(inputDto.getUsername());
                                                        return allowPay;
                                                }).toList());
                                this.externalUserService.createAllowPays(inputDto.getAllowPays());
                        }

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage("Registered sucessfully")
                                        .getResponse());

                } catch (Exception e) {
                        throw e;
                } finally {
                        ;
                }

        }

        @PostMapping("/new-token")
        public ResponseEntity<Map<String, Object>> getNewToken(HttpServletRequest request,
                        @RequestBody CreateNewTokenDto inputDto,
                        HttpServletResponse response)
                        throws Exception {

                try {

                        Map<String, Object> data = new LinkedHashMap<>();
                        data.put("auth_token", this.jwtHelper
                                        .generateToken(this.jwtHelper.extractAllClaims(inputDto.getRefreshToken())));

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage("New auth token")
                                        .setData(data)
                                        .getResponse());
                } catch (Exception e) {
                        System.out.println(e);
                        throw new HttpException("Failed to refresh token", HttpStatus.INTERNAL_SERVER_ERROR);
                } finally {
                        ;
                }

        }

        @PostMapping("/logout")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> logout(HttpServletRequest request, HttpServletResponse response)
                        throws Exception {

                this.session.removeAttribute("client_id");

                try {

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage("Logout successful")
                                        .getResponse());

                } catch (Exception e) {
                        throw e;
                } finally {
                        ;
                }

        }

}
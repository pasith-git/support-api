package com.bp.api.filter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.bp.api.exceptions.HttpException;
import com.bp.api.helpers.JwtHelper;
import com.bp.api.helpers.UserAgentHelper;
import com.bp.api.helpers.query.DataFilter;
import com.bp.api.helpers.query.DataFormatTypeFilter;
import com.bp.api.helpers.query.DataOperatorTypeFilter;
import com.bp.api.helpers.query.DataTypeFilter;
import com.bp.api.models.JwtPayload;
import com.bp.api.models.QueryMode;
import com.bp.api.models.projectors.AllowedIpProjector;
import com.bp.api.models.projectors.AllowedPayProjector;
import com.bp.api.services.AllowedService;
import com.bp.api.services.TokenService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Aspect
@Component
public class WithAuthenticationAspect {

    private static final Logger logger = LogManager.getLogger(PreRequestFilter.class);

    @Autowired
    private HttpServletRequest request;

    @Autowired
    private HttpServletResponse response;

    @Autowired
    private UserAgentHelper userAgentHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private JwtHelper jwtHelper;

    @Autowired
    private HttpSession session;

    @Autowired
    private AllowedService allowedService;

    @Before("@within(withAuthentication) || @annotation(withAuthentication)")
    public Boolean authenticate(WithAuthentication withAuthentication) throws Exception {
        try {
            List<String> requiredRoles = new ArrayList<String>(Arrays.asList(withAuthentication.roles()));
            String authHeader = request.getHeader("Authorization");
            return isAuthenticated(authHeader, requiredRoles);
        } catch (Exception e) {
            throw e;
        }
    }

    public Boolean isAuthenticated(String authHeader, List<String> requiredRoles)
            throws Exception {
        String authCookieValue = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            authCookieValue = authHeader.substring(7);
        } /*
           * else {
           * if (tokenInfo != null) {
           * if (tokenInfo.getExpiresAt().isAfter(Instant.now())) {
           * authCookieValue = tokenInfo.getToken();
           * }
           * }
           * }
           */

        try {
            if (authCookieValue != null) {
                Map<String, Object> jwtPayload = this.jwtHelper.extractAllClaims(authCookieValue);

                if (jwtPayload.get("client_id") == null || session.getAttribute("client_id") == null) {
                    throw new HttpException("Unauthorized", HttpStatus.UNAUTHORIZED);
                }

                if (!jwtPayload.get("client_id").equals(session.getAttribute("client_id"))) {
                    throw new HttpException("Unauthorized", HttpStatus.UNAUTHORIZED);
                }

                JwtPayload activeSession = objectMapper.convertValue(jwtPayload,
                        new TypeReference<JwtPayload>() {

                        });

                List<DataFilter> allowIpdataFilters = new ArrayList<DataFilter>();

                allowIpdataFilters.add(new DataFilter("aie", "ai.ex_source", DataTypeFilter.FILTER,
                        DataOperatorTypeFilter.EQUAL,
                        DataFormatTypeFilter.STRING,
                        Optional.of(activeSession.getUsername())));

                List<Map<String, Object>> baseAllowedIpData = this.allowedService.getIps(allowIpdataFilters,
                        Optional.of(List.of()),
                        Optional.of(List.of()), QueryMode.SPECIFIC);

                List<AllowedIpProjector> activeAllowedIps = this.objectMapper.convertValue(baseAllowedIpData,
                        new TypeReference<List<AllowedIpProjector>>() {

                        });

                List<DataFilter> allowPaydataFilters = new ArrayList<DataFilter>();

                allowPaydataFilters.add(new DataFilter("ape", "ap.ex_source", DataTypeFilter.FILTER,
                        DataOperatorTypeFilter.EQUAL,
                        DataFormatTypeFilter.STRING,
                        Optional.of(activeSession.getUsername())));

                List<Map<String, Object>> allowPayData = this.allowedService.getPays(allowPaydataFilters,
                        Optional.of(List.of()),
                        Optional.of(List.of()), QueryMode.SPECIFIC);

                List<AllowedPayProjector> activeAllowedPays = this.objectMapper.convertValue(allowPayData,
                        new TypeReference<List<AllowedPayProjector>>() {

                        });

                activeSession.setAllowedIps(activeAllowedIps);
                activeSession.setAllowedPays(activeAllowedPays);

                if (!activeSession.getIpAddress().equals(userAgentHelper.getClientIp(request))) {
                    logger.error("IP not matched");
                    throw new HttpException("Unauthorized", HttpStatus.UNAUTHORIZED);
                }

                request.setAttribute("activeSession", activeSession);

                return true;

            } else {
                throw new HttpException("Unauthorized", HttpStatus.UNAUTHORIZED);
            }

        } catch (Exception e) {
            throw new HttpException("Unauthorized", HttpStatus.UNAUTHORIZED);
        } finally {
            ;
        }

    }
}
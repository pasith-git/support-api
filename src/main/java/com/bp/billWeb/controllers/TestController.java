package com.bp.billWeb.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bp.billWeb.builders.ResponseBuilder;
import com.bp.billWeb.configs.AppPropertiesConfig;
import com.bp.billWeb.configs.BrPropertiesConfig;
import com.bp.billWeb.filter.WithAuthentication;
import com.bp.billWeb.helpers.CookieHelper;
import com.bp.billWeb.helpers.UserAgentHelper;
import com.bp.billWeb.services.SessionService;
import com.bp.billWeb.services.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("${api-prefix}/test")
@Validated
public class TestController {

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
    private ObjectMapper objectMapper;

    @Autowired
    private CookieHelper cookieHelper;

    @GetMapping
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> reachCheckPoint(HttpServletRequest request,
            HttpServletResponse response) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .getResponse());
        } catch (Exception e) {
            throw e;
        }

    }
}

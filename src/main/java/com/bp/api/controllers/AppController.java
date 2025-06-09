package com.bp.api.controllers;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bp.api.builders.ResponseBuilder;
import com.bp.api.filter.WithAuthentication;
import com.bp.api.models.JwtPayload;
import com.bp.api.services.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}/")
public class AppController {

        @Autowired
        private AuthService authService;

        /*
         * @GetMapping("/health")
         * public ResponseEntity<Map<String, Object>> checkHealth(HttpServletRequest
         * request,
         * HttpServletResponse response) throws Exception {
         * 
         * return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
         * .setTimestamp()
         * .setMethod(request.getMethod())
         * .setPath(request.getRequestURI())
         * .setData(base64Key)
         * .getResponse());
         * }
         */

        @PostMapping("/encode")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> encode(HttpServletRequest request,
                        HttpServletResponse response,
                        @Valid @RequestBody Map<String, Object> inputDto) throws Exception {

                JwtPayload draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((JwtPayload) request.getAttribute("activeSession")).get()
                                : new JwtPayload();

                try {
                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setData(Map.of("signature", this.authService.encryptData(
                                                        draftSession.getApiKey(),
                                                        inputDto)))
                                        .getResponse());
                } catch (Exception e) {
                        throw e;
                } finally {
                        ;
                }
        }

        @PostMapping("/decode")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> decode(HttpServletRequest request,
                        HttpServletResponse response,
                        @Valid @RequestBody Map<String, Object> inputDto) throws Exception {

                JwtPayload draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((JwtPayload) request.getAttribute("activeSession")).get()
                                : new JwtPayload();

                String signature = inputDto.get("signature") != null
                                ? inputDto.get("signature").toString()
                                : null;

                try {
                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setData(this.authService.decryptData(
                                                        draftSession.getApiKey(),
                                                        signature))
                                        .getResponse());
                } catch (

                Exception e) {
                        throw e;
                } finally {
                        ;
                }
        }

}
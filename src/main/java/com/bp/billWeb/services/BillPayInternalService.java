package com.bp.billWeb.services;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.bp.billWeb.configs.BpiPropertiesConfig;
import com.bp.billWeb.dto.billPayInternal.GetUserInfoDto;
import com.bp.billWeb.exceptions.HttpException;
import com.bp.billWeb.models.billPay.GetUserInfoResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class BillPayInternalService {
    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private BpiPropertiesConfig bpiPropertiesConfig;

    @Autowired
    private ObjectMapper objectMapper;

    public GetUserInfoResponse executeGetUserInfo(String bpiToken, GetUserInfoDto inputDto)
            throws Exception {

        try {
            String url = bpiPropertiesConfig.getBpiUrl() + "/user/info";
            inputDto.setXRef("BW" + System.currentTimeMillis());

            HttpHeaders headers = new HttpHeaders();
            headers.add("Authorization", String.format("Bearer %s", bpiToken));

            ResponseEntity<Map<String, Object>> responseEntity = restTemplate.exchange(url, HttpMethod.POST,
                    new HttpEntity<>(inputDto, headers), new ParameterizedTypeReference<Map<String, Object>>() {
                    });
            Map<String, Object> body = responseEntity.getBody();

            if (body != null) {
                String responseCode = (String) body.getOrDefault("resCode", "");
                String error = (String) body.getOrDefault("error", "");

                if (!responseCode.equals("00")) {
                    throw new HttpException(error, HttpStatus.INTERNAL_SERVER_ERROR);
                }

            }
            return this.objectMapper.convertValue(body, new TypeReference<GetUserInfoResponse>() {
            });

        } catch (Exception e) {
            if (e instanceof HttpClientErrorException) {
                if (!((HttpClientErrorException) e).getStatusCode().equals(HttpStatusCode.valueOf(200))) {
                    return executeGetUserInfo(executeGetToken(), inputDto);
                } else {
                    throw e;
                }
            } else {
                throw e;
            }
        }

    }

    public String executeGetToken()
            throws Exception {
        String url = bpiPropertiesConfig.getBpiUrl() + "/auth/gettoken";

        Map<String, Object> loginDto = new HashMap<>();

        loginDto.put("tokenName", bpiPropertiesConfig.getBpiTokenName());
        loginDto.put("secret", bpiPropertiesConfig.getBpiSecret());


        ResponseEntity<Map<String, Object>> responseEntity = restTemplate.exchange(url, HttpMethod.POST,
                new HttpEntity<>(loginDto), new ParameterizedTypeReference<Map<String, Object>>() {
                });
        Map<String, Object> body = responseEntity.getBody();

        String token = "";

        if (body != null) {
            String responseCode = (String) body.getOrDefault("resCode", "");
            String responseDesc = (String) body.getOrDefault("resMessage", "");
            String error = (String) body.getOrDefault("error", "");
            if (!responseCode.equals("00")) {
                throw new HttpException(responseDesc, HttpStatus.UNAUTHORIZED);
            }
            token = (String) ((Map<?, ?>) body.get("data")).get("token");
            bpiPropertiesConfig.setBpiToken(token);
        }
        return token;
    }

}

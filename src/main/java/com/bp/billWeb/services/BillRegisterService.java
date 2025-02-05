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

import com.bp.billWeb.configs.BrPropertiesConfig;
import com.bp.billWeb.dto.CallProcedureDto;
import com.bp.billWeb.exceptions.HttpException;

@Service
public class BillRegisterService {

    private static final int MAX_RETRIES = 5;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private BrPropertiesConfig brPropertiesConfig;

    public Map<String, Object> executeCallProcedure(String bpToken, CallProcedureDto inputDto)
            throws Exception {

        try {
            String url = brPropertiesConfig.getBrUrl() + "/callProcedure";
            inputDto.setXRef("BW" + System.currentTimeMillis());

            HttpHeaders headers = new HttpHeaders();
            headers.add("Authorization", String.format("Bearer %s", bpToken));

            ResponseEntity<Map<String, Object>> responseEntity = restTemplate.exchange(url, HttpMethod.POST,
                    new HttpEntity<>(inputDto, headers), new ParameterizedTypeReference<Map<String, Object>>() {
                    });
            Map<String, Object> body = responseEntity.getBody();

            if (body != null) {
                String responseCode = (String) body.getOrDefault("responseCode", "");
                String error = (String) body.getOrDefault("error", "");

                if (!responseCode.equals("00")) {
                    throw new HttpException(error, HttpStatus.INTERNAL_SERVER_ERROR);
                }

            }
            return body;

        } catch (Exception e) {
            if (e instanceof HttpClientErrorException) {
                if (((HttpClientErrorException) e).getStatusCode().equals(HttpStatusCode.valueOf(401))) {
                    return executeCallProcedure(executeGetToken(), inputDto);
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
        String url = brPropertiesConfig.getBrUrl() + "/token";

        Map<String, Object> loginDto = new HashMap<>();

        loginDto.put("userName", brPropertiesConfig.getBrUsername());
        loginDto.put("password", brPropertiesConfig.getBrPassword());

        ResponseEntity<Map<String, Object>> responseEntity = restTemplate.exchange(url, HttpMethod.POST,
                new HttpEntity<>(loginDto), new ParameterizedTypeReference<Map<String, Object>>() {
                });
        Map<String, Object> body = responseEntity.getBody();

        String token = "";

        if (body != null) {
            String responseCode = (String) body.getOrDefault("responseCode", "");
            String responseDesc = (String) body.getOrDefault("responseDesc", "");
            String error = (String) body.getOrDefault("error", "");
            if (!responseCode.equals("00")) {
                System.out.println(body);
                throw new HttpException(responseDesc, HttpStatus.UNAUTHORIZED);
            }
            token = (String) ((Map<?, ?>) body.get("data")).get("token");
            brPropertiesConfig.setBrToken(token);
        }
        return token;
    }

}

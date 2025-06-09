package com.bp.api.services;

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

import com.bp.api.configs.BrPropertiesConfig;
import com.bp.api.dto.CallProcedureDto;
import com.bp.api.dto.CallProcedureMultiDto;
import com.bp.api.exceptions.HttpException;
import com.bp.api.helpers.StringHelper;
import com.bp.api.models.billRegister.CallProcedureResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class BillRegisterService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BrPropertiesConfig brPropertiesConfig;

    public Map<String, Object> executeMultiInsert(String bpToken, CallProcedureMultiDto inputDto)
            throws Exception {

        try {
            String url = brPropertiesConfig.getBrUrl() + "/callProcedure-multi";
            inputDto.setXRef("BE" + System.currentTimeMillis());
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

    public Map<String, Object> executeCallProcedure(String bpToken, CallProcedureDto inputDto)
            throws Exception {

        try {
            String url = brPropertiesConfig.getBrUrl() + "/callProcedure";
            inputDto.setXRef("BE" + System.currentTimeMillis());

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
                throw new HttpException(responseDesc, HttpStatus.UNAUTHORIZED);
            }
            token = (String) ((Map<?, ?>) body.get("data")).get("token");
            brPropertiesConfig.setBrToken(token);
        }
        return token;
    }

    public void executeSqlString(String sql) throws Exception {

        String queryBuilderStr = sql;

        Map<String, Object> parameters = new HashMap<>();
        String[] splittedQueryBuilderStr = StringHelper
                .splitStringIntoFourPartitions(StringHelper.encodeBase64(queryBuilderStr));
        parameters.put("p_str_partition_1", splittedQueryBuilderStr[0]);
        parameters.put("p_str_partition_2", splittedQueryBuilderStr[1]);
        parameters.put("p_str_partition_3", splittedQueryBuilderStr[2]);
        parameters.put("p_str_partition_4", splittedQueryBuilderStr[3]);

        CallProcedureDto callProcedureDto = new CallProcedureDto();
        callProcedureDto.setXRef(System.currentTimeMillis());
        callProcedureDto.setParameters(parameters);
        callProcedureDto.setProcedure("RECONCILE_GET_DATA");

        CallProcedureResponse body = objectMapper.convertValue(this
                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                new TypeReference<CallProcedureResponse>() {
                });
    }

}

package com.bp.api.services;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.bp.api.dto.InquiryDto;
import com.bp.api.dto.PaymentDto;
import com.bp.api.dto.ReverseDto;
import com.bp.api.exceptions.HttpException;
import com.bp.api.handlers.GlobalExceptionHandler;
import com.bp.api.models.RestApi;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ExternalService {

    private static final Logger logger = LogManager.getLogger(GlobalExceptionHandler.class);

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ErrorCodeService errorCodeService;

    @Autowired
    private RestApiService restApiService;

    @Autowired
    private ObjectMapper objectMapper;

    public Map<String, Object> inquiry(String exSource, String providerCode, InquiryDto inputDto)
            throws Exception {

        try {

            RestApi restApi = this.restApiService.getByServices(providerCode, "inquiryBalance", "INTERNAL");

            String url = UriComponentsBuilder
                    .fromHttpUrl(restApi.getUrl())
                    .pathSegment(restApi.getFunctions())
                    .toUriString();

            Map<String, Object> inquiry3rdDto = new HashMap<>();
            inquiry3rdDto.put("xRef", inputDto.getXref());
            inquiry3rdDto.put("exSource", exSource);
            inquiry3rdDto.put("userRequest", "BILLPAY");
            inquiry3rdDto.put("action", "INQ");
            inquiry3rdDto.put("consumerNo", inputDto.getConsumerNo());
            inquiry3rdDto.put("providerCode", inputDto.getProviderCode());

            logger.info("Request Third Party URI: " + url);
            logger.info("Request Third Party Body: " + this.objectMapper.writeValueAsString(inquiry3rdDto));

            ResponseEntity<Map<String, Object>> responseEntity = restTemplate.exchange(url, HttpMethod.POST,
                    new HttpEntity<>(inquiry3rdDto), new ParameterizedTypeReference<Map<String, Object>>() {
                    });
            Map<String, Object> body = responseEntity.getBody();

            if (body != null) {
                String responseCode = (String) body.getOrDefault("responseCode", "");
                String responseDesc = "Unknown error";
                try {
                    responseDesc = this.errorCodeService.getByErrorCode(responseCode).getErrorDesc();
                } catch (Exception e) {
                    ;
                }

                if (!responseCode.equals("00")) {
                    throw new HttpException(Map.of("responseCode", responseCode, "responseDesc", responseDesc),
                            HttpStatus.INTERNAL_SERVER_ERROR);
                }
            }

            return body;

        } catch (Exception e) {
            throw e;
        }

    }

    public Map<String, Object> pay(String exSource, String providerCode, PaymentDto inputDto)
            throws Exception {

        try {
            RestApi restApi = this.restApiService.getByServices(providerCode, "createTransaction", "INTERNAL");

            String url = UriComponentsBuilder
                    .fromHttpUrl(restApi.getUrl())
                    .pathSegment(restApi.getFunctions())
                    .toUriString();

            Map<String, Object> inquiry3rdDto = new HashMap<>();
            inquiry3rdDto.put("xRef", inputDto.getXref());
            inquiry3rdDto.put("exSource", exSource);
            inquiry3rdDto.put("userRequest", "BILLPAY");
            inquiry3rdDto.put("action", "PAY");
            inquiry3rdDto.put("consumerNo", inputDto.getConsumerNo());
            inquiry3rdDto.put("providerCode", inputDto.getProviderCode());
            inquiry3rdDto.put("txnAmt", inputDto.getAmount().toBigInteger());

            inquiry3rdDto.put("txnAcc", inputDto.getAccNo());
            inquiry3rdDto.put("txnAccType", inputDto.getAcctType());
            inquiry3rdDto.put("txnAccCcy", inputDto.getAcctCcy());
            inquiry3rdDto.put("paymentType", "ACC");

            logger.info("Request Third Party URI: " + url);
            logger.info("Request Third Party Body: " + this.objectMapper.writeValueAsString(inquiry3rdDto));

            ResponseEntity<Map<String, Object>> responseEntity = restTemplate.exchange(url, HttpMethod.POST,
                    new HttpEntity<>(inquiry3rdDto), new ParameterizedTypeReference<Map<String, Object>>() {
                    });
            Map<String, Object> body = responseEntity.getBody();

            if (body != null) {
                String responseCode = (String) body.getOrDefault("responseCode", "");
                String responseDesc = "Unknown error";
                try {
                    responseDesc = this.errorCodeService.getByErrorCode(responseCode).getErrorDesc();
                } catch (Exception e) {
                    ;
                }

                if (!responseCode.equals("00")) {
                    throw new HttpException(Map.of("responseCode", responseCode, "responseDesc", responseDesc),
                            HttpStatus.INTERNAL_SERVER_ERROR);
                }

            }
            return body;

        } catch (Exception e) {
            throw e;
        }

    }

    public Map<String, Object> reverse(String exSource, String providerCode, ReverseDto inputDto)
            throws Exception {

        try {
            RestApi restApi = this.restApiService.getByServices(providerCode, "reverseTransaction", "INTERNAL");

            String url = UriComponentsBuilder
                    .fromHttpUrl(restApi.getUrl())
                    .pathSegment(restApi.getFunctions())
                    .toUriString();

            Map<String, Object> inquiry3rdDto = new HashMap<>();
            inquiry3rdDto.put("xRef", inputDto.getXref());
            inquiry3rdDto.put("originalxRef", inputDto.getOriginalXref());
            inquiry3rdDto.put("exSource", exSource);
            inquiry3rdDto.put("userRequest", "BILLPAY");
            inquiry3rdDto.put("action", "REV");
            inquiry3rdDto.put("consumerNo", inputDto.getConsumerNo());
            inquiry3rdDto.put("providerCode", inputDto.getProviderCode());
            inquiry3rdDto.put("txnAmt", inputDto.getAmount().toBigInteger());

            logger.info("Request Third Party URI: " + url);
            logger.info("Request Third Party Body: " + this.objectMapper.writeValueAsString(inquiry3rdDto));

            ResponseEntity<Map<String, Object>> responseEntity = restTemplate.exchange(url, HttpMethod.POST,
                    new HttpEntity<>(inquiry3rdDto), new ParameterizedTypeReference<Map<String, Object>>() {
                    });
            Map<String, Object> body = responseEntity.getBody();

            if (body != null) {
                String responseCode = (String) body.getOrDefault("responseCode", "");
                String responseDesc = "Unknown error";
                try {
                    responseDesc = this.errorCodeService.getByErrorCode(responseCode).getErrorDesc();
                } catch (Exception e) {
                    ;
                }

                if (!responseCode.equals("00")) {
                    throw new HttpException(Map.of("responseCode", responseCode, "responseDesc", responseDesc),
                            HttpStatus.INTERNAL_SERVER_ERROR);
                }

            }
            return body;

        } catch (Exception e) {
            throw e;
        }

    }
}
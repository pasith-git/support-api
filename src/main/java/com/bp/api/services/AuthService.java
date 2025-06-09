package com.bp.api.services;

import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.bp.api.exceptions.HttpException;
import com.bp.api.helpers.IpHelper;
import com.bp.api.helpers.RsaHelper;
import com.bp.api.models.ErrorCode;
import com.bp.api.models.JwtPayload;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class AuthService {
    @Autowired
    private RsaHelper rsaHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ErrorCodeService errorCodeService;

    public JwtPayload getAllowedIp(JwtPayload jwtPayload, String exSource, String ip) throws Exception {
        try {

            if (IpHelper.isLocalhost(ip)) {
                return jwtPayload;
            }

            if (!jwtPayload.getAllowedIps().stream().anyMatch(v -> v.getIpAddress().equals(ip))) {
                throw new Exception("Your IP is not allowed");
            }

            return jwtPayload;

        } catch (Exception e) {
            ErrorCode errorCode = this.errorCodeService.getByErrorCode("306");
            throw new HttpException(
                    Map.of("responseCode", errorCode.getErrorCode(), "responseDesc", errorCode.getErrorDesc()),
                    HttpStatus.FORBIDDEN);
        }

    }

    public JwtPayload getAllowedPay(JwtPayload jwtPayload, String serviceCode, String providerCode) throws Exception {
        try {

            if (!jwtPayload.getAllowedPays().stream().anyMatch(
                    v -> v.getServiceCode().equals(serviceCode) && v.getProviderCode().equals(providerCode))) {
                throw new Exception("Your're not allowed to pay");
            }

            return jwtPayload;

        } catch (Exception e) {
            ErrorCode errorCode = this.errorCodeService.getByErrorCode("306");
            throw new HttpException(
                    Map.of("responseCode", errorCode.getErrorCode(), "responseDesc", errorCode.getErrorDesc()),
                    HttpStatus.FORBIDDEN);
        }
    }

    public String encryptData(String apiKeyValue, Map<String, Object> data) throws Exception {
        SecretKey aesKey = null;
        String encryptedData = null;
        try {
            aesKey = rsaHelper.readAESKey(apiKeyValue);
            encryptedData = Base64.getEncoder()
                    .encodeToString(
                            rsaHelper.encryptDataWithAES(objectMapper.writeValueAsString(data), aesKey));
            return encryptedData;
        } catch (Exception e) {
            throw new HttpException(Map.of("responseCode", "92", "responseDesc", "Invalid signature"),
                    HttpStatus.BAD_REQUEST);
        }
    }

    public Map<String, Object> decryptData(String apiKeyValue, String signature) throws Exception {
        SecretKey aesKey = null;
        Map<String, Object> inputData = new LinkedHashMap<>();

        try {
            aesKey = rsaHelper.readAESKey(apiKeyValue);
            System.out.println(rsaHelper.decryptDataWithAES(signature, aesKey));
            inputData = objectMapper.readValue(rsaHelper.decryptDataWithAES(signature, aesKey),
                    new TypeReference<Map<String, Object>>() {
                    });

            return inputData;
        } catch (Exception e) {
            throw new HttpException(Map.of("responseCode", "92", "responseDesc", "Invalid signature"),
                    HttpStatus.BAD_REQUEST);
        }
    }
}

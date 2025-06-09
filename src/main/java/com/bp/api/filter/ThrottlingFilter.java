package com.bp.api.filter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.bp.api.builders.QueryBuilder;
import com.bp.api.builders.ResponseBuilder;
import com.bp.api.configs.AppPropertiesConfig;
import com.bp.api.exceptions.HttpException;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class ThrottlingFilter implements Filter {
    @Autowired
    private AppPropertiesConfig appPropertiesConfig;

    @Autowired
    private ObjectMapper objectMapper;

    private static final Logger logger = LogManager.getLogger(QueryBuilder.class);

    private Bucket createNewBucket(ServletRequest servletRequest) throws HttpException {

        try {

            HttpServletRequest request = (HttpServletRequest) servletRequest;

            Refill refill = Refill.intervally(appPropertiesConfig.getAppRateLimitTokens(),
                    Duration.ofSeconds(appPropertiesConfig.getAppRefillInSeconds()));
            Bandwidth limit = Bandwidth.classic(appPropertiesConfig.getAppRateLimitTokens(), refill);
            Bucket bucket = Bucket.builder()
                    .addLimit(limit)
                    .build();

            return bucket;
        } catch (Exception ex) {
            throw new HttpException(ex.toString(), HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    @Override
    public void doFilter(ServletRequest baseRequest, ServletResponse baseResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) baseRequest;
        HttpServletResponse response = (HttpServletResponse) baseResponse;

        try {

            HttpSession session = request.getSession(true);

            Bucket bucket = (Bucket) session.getAttribute("throttler-");
            if (bucket == null) {
                bucket = createNewBucket(request);
                session.setAttribute("throttler-", bucket);
            }

            if (bucket.tryConsume(1)) {
                chain.doFilter(baseRequest, baseResponse);
            } else {
                response.setHeader("Access-Control-Allow-Origin", request.getHeader("Origin"));
                response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
                response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
                response.setHeader("Access-Control-Allow-Credentials", "true");
                response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                response.setHeader("Access-Control-Expose-Headers",
                        "X-total-length, PP-auth-token, X-Authorization-Refresh, X-status, X-status-desc");
                response.setHeader("X-Status", "maintenance");

                response.setContentType("application/json");

                Map<String, Object> requestBody = new ResponseBuilder()
                        .setTimestamp()
                        .setMethod(request.getMethod())
                        .setPath(request.getRequestURI())
                        .setStatus(HttpStatus.TOO_MANY_REQUESTS)
                        .setMessage("Too many request")
                        .getResponse();

                response.getWriter().write(this.objectMapper.writeValueAsString(requestBody));
                return;
            }

        } catch (Exception e) {
            throw e;
        }

    }

}

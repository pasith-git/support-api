package com.bp.api.filter;

import java.io.CharArrayWriter;
import java.io.IOException;
import java.io.PrintWriter;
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
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

@Component
@Order(2)
public class PreAppFilter implements Filter {

    @Autowired
    private AppPropertiesConfig appPropertiesConfig;

    @Autowired
    private ObjectMapper objectMapper;

    private static final Logger logger = LogManager.getLogger(QueryBuilder.class);

    @Override
    public void doFilter(ServletRequest baseRequest, ServletResponse baseResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) baseRequest;
        HttpServletResponse response = (HttpServletResponse) baseResponse;

        if (!this.appPropertiesConfig.isAppActive()) {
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
                    .setStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                    .setMessage(this.appPropertiesConfig.getAppUnactiveMessage())
                    .getResponse();

            response.getWriter().write(this.objectMapper.writeValueAsString(requestBody));
            return;
        }

        try {

            chain.doFilter(baseRequest, baseResponse);

        } catch (Exception e) {
            throw e;
        }

    }

    private static class CharResponseWrapper extends HttpServletResponseWrapper {
        private CharArrayWriter charWriter = new CharArrayWriter();

        public CharResponseWrapper(HttpServletResponse response) {
            super(response);
        }

        @Override
        public PrintWriter getWriter() {
            return new PrintWriter(charWriter);
        }

        @Override
        public String toString() {
            return charWriter.toString();
        }
    }
}

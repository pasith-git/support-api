package com.bp.api.filter;

import java.io.IOException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;

import com.bp.api.builders.QueryBuilder;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

@Component
@Order(1)
public class PreRequestFilter implements Filter {
    private static final Logger logger = LogManager.getLogger(QueryBuilder.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        if (request instanceof HttpServletRequest) {
            HttpServletRequest httpServletRequest = (HttpServletRequest) request;
            ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(httpServletRequest);
            chain.doFilter(wrappedRequest, response);

            byte[] requestBody = wrappedRequest.getContentAsByteArray();
            String body = new String(requestBody, wrappedRequest.getCharacterEncoding());
            logger.info("Request URI: " + httpServletRequest.getRequestURI());
            logger.info("Request Body: " + body);
        } else {
            chain.doFilter(request, response);
        }
    }
}

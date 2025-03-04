package com.bp.billWeb.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import com.bp.billWeb.handlers.CustomBinaryWebSocketHandler;
import com.bp.billWeb.handlers.CustomTextWebSocketHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(customTextWebSocket(), "/ws/data").setAllowedOriginPatterns("*");
        registry.addHandler(customBinaryWebSocket(), "/ws/file").setAllowedOriginPatterns("*");
    }

    @Bean
    public WebSocketHandler customTextWebSocket() {
        return new CustomTextWebSocketHandler();
    }

    @Bean
    public WebSocketHandler customBinaryWebSocket() {
        return new CustomBinaryWebSocketHandler();
    }

}

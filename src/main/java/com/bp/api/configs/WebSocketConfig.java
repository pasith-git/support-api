package com.bp.api.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import com.bp.api.handlers.CustomBinaryWebSocketHandler;
import com.bp.api.handlers.CustomNotificationTextWebSocketHandler;
import com.bp.api.handlers.CustomTextWebSocketHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(customTextWebSocket(), "/ws/data").setAllowedOriginPatterns("*");
        registry.addHandler(customNotificationTextWebSocket(), "/ws/notification").setAllowedOriginPatterns("*");
        registry.addHandler(customBinaryWebSocket(), "/ws/file").setAllowedOriginPatterns("*");
    }

    @Bean
    public WebSocketHandler customNotificationTextWebSocket() {
        return new CustomNotificationTextWebSocketHandler();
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

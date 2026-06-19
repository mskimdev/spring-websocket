package com.tenco.web_socket_step.stomp;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // 클라이언트는 웹소켓 연결을 하기 위해서 경로 ws://localhost:8080/ws-stmp 연결을 시도
        registry.addEndpoint("/ws-stomp").setAllowedOrigins("*");
        // CORS(교차 출처 허용) : 현재는 모든 도메인에서 요청 및 응답 허용
        // 실무 운영 환경에서는 특정 도메인을 등록해서 사용
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {

        // 1. 우체통 설정 - 발행 경로 설정
        // 클라이언트가 서버에게 편지를보낼 때(송신) 붙이는 시작 주소(접두사)
        // 예) /pub/chat/message 로 메시지를 던지면 @MessageMapping() 으로 받음
        registry.setApplicationDestinationPrefixes("/pub");

        // 2. 개인 우편함 설정 - 구독 설정
        // 클라이언트가 서버로부터 편지를 받기 위해(수신) 대기하는 시작 주소(접두사)
        // enableSimpleBroker : 외부 브로커(카프카, 래빗MQ ..) 연동 없이
        // 스프링 부트 내장 사용
        // 클라이언트가 /sub/chat/{roomId} 를 구독해두면 서버가 알아서 보내줌
        registry.enableSimpleBroker("/sub");
    }
}

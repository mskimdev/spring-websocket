package com.tenco.web_socket_step.sse;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SseChatService {
    private final SseChatRepository sseChatRepository;

    // 접속한 클라이언트들을 보관할 자료구조
    // ConcurrentHashMap : 멀티스레드에 안전
    private final Map<String, SseEmitter> emitterMap = new ConcurrentHashMap<>();

    // 1. 클라이언트가 접속하면 호출됨(SSE 연결)
    public SseEmitter createConnection(String clientId){
        // 파이프 라인 연결 - 유지시간 60초 권장
        SseEmitter emitter = new SseEmitter(60 * 1000L);
        // 보관
        emitterMap.put(clientId, emitter);
        // 필수 콜백 함수 등록 처리
        // 연결 종료/ 타임아웃 시 Map 목록에서 제거 처리 (불필요한 메모리 누수 방지)
        emitter.onCompletion(() -> emitterMap.remove(clientId));
        emitter.onTimeout(() -> emitterMap.remove(clientId));
        emitter.onError((e) -> emitterMap.remove(clientId));

        try {
            emitter.send(SseEmitter.event().name("connect").data("연결됨"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return emitter;
    }

    // 2. DB에 저장된 채팅 글 조회 기능
    public List<SseChat> findAll(){
        return sseChatRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    // 3. Message 저장
    @Transactional
    public void addMessage(String message, String sender){
        sseChatRepository.save(SseChat.builder().message(message).sender(sender).build());

        broadcast(message, sender);
    }

    private void broadcast(String message, String sender){

        String formattedMsg = sender + ": " + message;

        emitterMap.forEach((id, emitter) -> {
            try {
                emitter.send(SseEmitter.event().name("newMessage").data(formattedMsg));
            } catch (IOException e) {
                // 전송 실패시 map에서 제거
                emitterMap.remove(id);
            }
        });
    }
}

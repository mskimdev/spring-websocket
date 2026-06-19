package com.tenco.web_socket_step.stomp;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StompChatService {

    private final StompChatRepository stompChatRepository;

    // 스프링에서 제공하는 메시지 전용 템플릿
    private final SimpMessagingTemplate template;

    // 저장 -> 발송
    @Transactional
    public void sendAndBroadCast(Long roomId, String msg, String sender){
        StompChat stompChat = StompChat.builder().message(msg).sender(sender).roomId(roomId).build();

        stompChatRepository.save(stompChat);

        String formattedMsg = sender + ": " + msg;
        template.convertAndSend("/sub/chat/" + roomId, formattedMsg);
    }

    public List<StompChat> findMessageByRoomId(Long roomId){
        return stompChatRepository.findByRoomId(roomId);
    }


}

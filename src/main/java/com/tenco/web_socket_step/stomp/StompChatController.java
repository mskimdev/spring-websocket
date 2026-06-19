package com.tenco.web_socket_step.stomp;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class StompChatController {
    private final StompChatService stompChatService;

    @GetMapping("/stomp/chat/{roomId}")
    public String index(@PathVariable Long roomId, Model model){

        model.addAttribute("chatList", stompChatService.findMessageByRoomId(roomId));
        model.addAttribute("roomId", roomId);
        return "stomp/index";
    }

    @MessageMapping("/chat/message/{roomId}")
    public void rcvMsg(
            @DestinationVariable Long roomId,
            Map<String, String> payload){

        String sender = payload.get("sender");
        String msg = payload.get("msg");

        stompChatService.sendAndBroadCast(roomId, msg, sender);
    }
}

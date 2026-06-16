package com.tenco.web_socket_step.sse;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Random;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class SseChatController {

    private final SseChatService sseChatService;

    // 1. 채팅방 화면
    @GetMapping("/sse/chat")
    public String index(Model model){
        model.addAttribute("chatList", sseChatService.findAll());
        return "sse/index";
    }

    @PostMapping("/sse/send")
    public String send(@RequestParam String msg,
                       @RequestParam String sender){
        sseChatService.addMessage(msg, sender);
        return "redirect:/sse/chat";
    }



    // produces : 서버측에서 이러한 데이터를 생산한다.
    // 일반적인 코드를 작성할 때 기본적으로 다 생략 했었음
    // produces = MediaType.TEXT_HTML_VALUE -> HTML 파일 형식 (뷰 리졸브)
    // produces = MediaType.APPLICATION_JSON_VALUE -> JSON

    // HTTP/1.1 OK
    // Content-Type: text/event-stream;charset=UTF-8

    // 2. 클라이언트가 이 주소를 구독 함
    @GetMapping(value = "/sse/connect", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ResponseBody
    public SseEmitter connect(){
        // clientId는 서버측에서만 관리하는 값이다. (js 측은 전혀 몰라도 됨)
        return sseChatService.createConnection(UUID.randomUUID().toString());
    }
}

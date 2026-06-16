package com.tenco.web_socket_step.polling;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PollingChatService {

    private final PollingCharRepository pollingCharRepository;


    @Transactional
    public void save(String message, String sender){
        PollingChat pollingChat = PollingChat.builder().message(message).sender(sender).build();
        pollingCharRepository.save(pollingChat);
    }

    public List<PollingChat> findAll(){
        Sort sort = Sort.by(Sort.Direction.ASC, "id");

        return pollingCharRepository.findAll(sort);
    }
}

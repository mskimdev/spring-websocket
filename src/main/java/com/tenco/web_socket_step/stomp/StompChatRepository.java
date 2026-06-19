package com.tenco.web_socket_step.stomp;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StompChatRepository extends JpaRepository<StompChat, Long> {
    List<StompChat> findByRoomId(Long roomId);

}

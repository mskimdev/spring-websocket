package com.tenco.web_socket_step.polling;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PollingCharRepository extends JpaRepository<PollingChat, Long> {
}

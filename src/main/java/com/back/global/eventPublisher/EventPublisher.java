package com.back.global.eventPublisher;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor //final이 붙은 필드를 매개변수로 받는 생성자를 Lombok이 자동으로 만들어 줌
@Service //EventPublisher 객체를 스프링이 빈으로 관리
public class EventPublisher {
    private final ApplicationEventPublisher applicationEventPublisher;

    public void publish(Object event){
        applicationEventPublisher.publishEvent(event);
    }

}

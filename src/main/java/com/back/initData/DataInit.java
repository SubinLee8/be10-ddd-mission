package com.back.initData;

import com.back.entity.Member;
import com.back.service.MemberService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.transaction.annotation.Transactional;

@Configuration //스프링 설정용 클래스
@Slf4j
public class DataInit {
    private final DataInit self;
    private final MemberService memberService;

    //자기자신의 프록시를 주입받고있기 때문에 @Lazy를 써야 순환문제가 일어나지 않음.
    public DataInit(@Lazy DataInit self, MemberService memberService) {
        this.self = self;
        this.memberService = memberService;
    }

    @Bean
    public ApplicationRunner baseInitDataRunner() {
        return args -> {
            self.makeBaseMembers();
        };
    }

    //같은 클래스 안에서 자기 메서드를 부르면 프록시(트랜잭션을 동작하는 객체)를 건너뜀.
    //그래서 일부러 Spring이 만든 자기 자신의 프록시(self) 를 주입받아서 그걸로 호출


    @Transactional
    public void makeBaseMembers() {
        if (memberService
                .count() > 0) return;

        Member systemMember = memberService.join("system", "1234", "시스템");
        Member holdingMember = memberService.join("holding", "1234", "홀딩");
        Member adminMember = memberService.join("admin", "1234", "관리자");
        Member user1Member = memberService.join("user1", "1234", "유저1");
        Member user2Member = memberService.join("user2", "1234", "유저2");
        Member user3Member = memberService.join("user3", "1234", "유저3");
    }



}

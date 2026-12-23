package com.back.boundedContext.member.app;

import com.back.boundedContext.member.domain.Member;
import com.back.boundedContext.member.out.MemberRepository;
import com.back.global.dto.RsData;
import com.back.global.exception.DomainException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberJoinUseCase {
    private final MemberRepository memberRepository;

    public RsData<Member> join(String username, String password, String nickname) {
        memberRepository.findByUsername(username).ifPresent(member -> {
            throw new DomainException("409-1", "이미 존재하는 username 입니다.");
        }); //이때 exception도 rsdata로 주면 스프링 입장에선 실패한 조인이라고 인식하지 못한다.

        Member member = memberRepository.save(new Member(username, password, nickname));

        return new RsData<>("200-2","%d 회원 생성 성공".formatted(member.getId()),member);
    }
}

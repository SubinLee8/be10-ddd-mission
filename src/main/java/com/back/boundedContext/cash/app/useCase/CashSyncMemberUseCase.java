package com.back.boundedContext.cash.app.useCase;

import com.back.boundedContext.cash.domain.CashMember;
import com.back.boundedContext.cash.out.CashMemberRepository;
import com.back.global.eventPublisher.EventPublisher;
import com.back.shared.cash.dto.CashMemberDto;
import com.back.shared.cash.event.CashMemberCreatedEvent;
import com.back.shared.member.dto.MemberDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CashSyncMemberUseCase {
    private final EventPublisher eventPublisher;
    private final CashMemberRepository cashMemberRepository;

    //회원 생성 시 수정 시 둘 다 작동.
    public CashMember syncMember(MemberDto member) {
        //생성인지 수정인지 확인
        boolean isNew = !cashMemberRepository.existsById(member.getId());

        //싱크
        CashMember _member = cashMemberRepository.save(
                new CashMember(
                        member.getId(),
                        member.getCreateDate(),
                        member.getModifyDate(),
                        member.getUsername(),
                        "",
                        member.getNickname(),
                        member.getActivityScore()
                )
        );

        //수정이 아닌 새로 생성된 회원일 때 지갑생성 이벤트 발행.
        if (isNew) {
            eventPublisher.publish(
                    new CashMemberCreatedEvent(
                            new CashMemberDto(_member)
                    )
            );
        }

        return _member;
    }
}
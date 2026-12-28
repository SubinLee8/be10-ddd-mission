package com.back.boundedContext.member.domain;


import com.back.shared.member.domain.SourceMember;
import com.back.shared.member.dto.MemberDto;
import com.back.shared.member.event.MemberModifiedEvent;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "MEMBER_MEMBER") //테이블이름을 도메인과 다르게 지정, 구분하기위해
@NoArgsConstructor //public Member() { }, 기본생성자를 자동으로 만든다.
public class Member extends SourceMember {
    //원본데이터를 가지고옴

    public int increaseActivityScore(int amount) {
        setActivityScore(getActivityScore() + amount);
        //Basemember의 Activity가 protected이지만 자식이라 접근 가능

        //이벤트 발행
        publishEvent(new MemberModifiedEvent(toDto()));
        return getActivityScore();
    }

    public Member(String username, String password, String nickname){
        super(username, password, nickname);
    }

    public MemberDto toDto() {
        return new MemberDto(
                getId(),
                getCreateDate(),
                getModifyDate(),
                getUsername(),
                getNickname(),
                getActivityScore()
        );
    }
}

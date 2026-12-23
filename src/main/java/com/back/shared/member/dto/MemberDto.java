package com.back.shared.member.dto;

import com.back.boundedContext.member.domain.Member;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
public class MemberDto {
    private int id;
    private String username;
    private String nickname;
    private int activityScore;
    private LocalDateTime createDate;
    private LocalDateTime modifyDate;

    public MemberDto(Member member){
        this.id=member.getId();
        this.username=member.getUsername();
        this.nickname=member.getNickname();
        this.createDate=member.getCreateDate();
        this.modifyDate=member.getCreateDate();
        this.activityScore=member.getActivityScore();
    }
}

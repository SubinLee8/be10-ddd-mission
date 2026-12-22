package com.back.boundedContext.member.entity;

import com.back.global.jpa.entity.BaseIdAndTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor //public Member() { }, 기본생성자를 자동으로 만든다.
public class Member extends BaseIdAndTime {
    //id, createDate, modifyDate을 갖게함.

    @Column(unique=true)
    private String username;
    private String password;
    private String nickname;
    private int activityScore;

    public int increaseActivityScore(int amount) {
        return this.activityScore += amount;
    }

    public Member(String username, String password, String nickname){
        this.username=username;
        this.password=password;
        this.nickname=nickname;
    }
}

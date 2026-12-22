package com.back.boundedContext.member.domain;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class MemberPolicy {
    private static final int PASSWORD_CHANGE_DAYS=90;

    public int getNeedToChangePasswordDays(){
        return PASSWORD_CHANGE_DAYS;
    }
    public boolean isNeedToChangePassword(LocalDateTime lastChangeDate){
        if(lastChangeDate==null) return true; //바꾼적이 없을 경우 무조건 true
        return lastChangeDate.plusDays(PASSWORD_CHANGE_DAYS).isBefore(LocalDateTime.now());

    }
    public Duration getNeedToChangePasswordPeriod(){
        return Duration.ofDays(PASSWORD_CHANGE_DAYS);
    }

}

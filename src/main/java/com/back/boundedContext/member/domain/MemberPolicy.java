package com.back.boundedContext.member.domain;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class MemberPolicy {
    private static int PASSWORD_CHANGE_DAYS;

    @Value("${custom.member.password.changeDays}")
    public void setPasswordChangeDays(int days) {
        PASSWORD_CHANGE_DAYS = days;
    }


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

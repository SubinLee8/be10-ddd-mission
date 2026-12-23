package com.back.shared.member.domain;

import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;

@MappedSuperclass
@Getter
@NoArgsConstructor
@Setter(AccessLevel.PROTECTED) //ReplicaMember를 PostMember가 상속받기 때문에 세터를 해놔야 포스트멤버에서 셋을 이용가능함.
public abstract class ReplicaMember extends BaseMember {
    //복제본용
    @Id
    private int id;
    private LocalDateTime createDate;
    private LocalDateTime modifyDate;

    public ReplicaMember(int id, LocalDateTime createDate, LocalDateTime modifyDate,
                         String username, String password, String nickname,
                         int activityScore) {
        super(username, password, nickname, activityScore);
        this.id = id;
        this.createDate = createDate;
        this.modifyDate = modifyDate;
    }

}

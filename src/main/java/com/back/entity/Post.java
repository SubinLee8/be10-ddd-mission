package com.back.entity;

import com.back.jpa.entity.BaseIdAndTime;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.NoArgsConstructor;

import static jakarta.persistence.FetchType.LAZY;

@Entity
@NoArgsConstructor
public class Post extends BaseIdAndTime {
    @ManyToOne(fetch = LAZY)
    private Member author;
    //Post가 Member를 직접 참조하면 회원 구조를 변경할 때 글 코드가 영향을 받으므로 좋지 않다.
    private String content;
    private String title;

    public Post(Member author, String content, String title){
        this.author=author;
        this.content=content;
        this.title=title;
    }
}

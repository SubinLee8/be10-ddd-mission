package com.back.boundedContext.post.domain;

import com.back.global.jpa.entity.BaseIdAndTime;
import com.back.shared.post.dto.PostCommentDto;
import com.back.shared.post.dto.PostDto;
import com.back.shared.post.event.PostCommentCreatedEvent;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.CascadeType.PERSIST;
import static jakarta.persistence.CascadeType.REMOVE;
import static jakarta.persistence.FetchType.LAZY;

@Getter
@Entity
@NoArgsConstructor
@Table(name = "POST_POST")
public class Post extends BaseIdAndTime {
    @ManyToOne(fetch = LAZY)
    private PostMember author;
    //Post가 Member를 직접 참조하면 회원 구조를 변경할 때 글 코드가 영향을 받으므로 좋지 않다.

    @Column(columnDefinition = "LONGTEXT")
    private String content;
    private String title;


    //post.comments를 만들어 comment와 관계를 연결하고 글이 지워지면 댓글도 지워지게 함.
    @OneToMany(mappedBy = "post", cascade = {PERSIST, REMOVE}, orphanRemoval = true)
    private List<PostComment> comments = new ArrayList<>(); //댓글 0일 때 초기화

    public Post(PostMember author, String content, String title){
        this.author=author;
        this.content=content;
        this.title=title;
    }

    public PostComment addComment(String content, PostMember author){
        PostComment postComment =new PostComment(this, author, content);
        comments.add(postComment);
        //author.increaseActivityScore(1);
        publishEvent(new PostCommentCreatedEvent(postComment.toDto()));
        return postComment;
    }

    public boolean hasComments(){
        return !comments.isEmpty();
    }

    public PostDto toDto() {
        return new PostDto(
                getId(),
                getCreateDate(),
                getModifyDate(),
                author.getId(),
                author.getNickname(),
                title,
                content
        );
    }
}

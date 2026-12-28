package com.back.shared.post.dto;

import com.back.boundedContext.post.domain.Post;
import com.back.standard.modelType.HasModelTypeCode;
import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

//DTO를 API통신에 보내기 위해서 JOSN 직렬화가  필요하다.
@AllArgsConstructor
@Getter
public class PostDto implements HasModelTypeCode {
    private final int id;
    private final LocalDateTime createDate;
    private final LocalDateTime modifyDate;
    private final int authorId;
    private final String authorName;
    private final String title;
    private final String content;

    @Override
    public String getModelTypeCode() {
        return "Post";
    }

}

package com.back.boundedContext.post.app;

import com.back.boundedContext.member.domain.Member;
import com.back.boundedContext.member.domain.MemberPolicy;
import com.back.boundedContext.post.domain.Post;
import com.back.boundedContext.post.domain.PostMember;
import com.back.boundedContext.post.out.PostRepository;
import com.back.global.dto.RsData;
import com.back.global.eventPublisher.EventPublisher;
import com.back.shared.member.out.MemberApiClient;
import com.back.shared.post.dto.PostDto;
import com.back.shared.post.event.PostCreatedEvent;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class PostWriteUseCase {
    private final PostRepository postRepository;
    private final EventPublisher eventPublisher;
    //private final MemberPolicy memberPolicy; -> 이제 직접 가져오지않는다.
    private final MemberApiClient memberApiClient;

    public RsData<Post> write(PostMember
                                      author, String content, String title){
        Post post=new Post(author,content, title);
        //author.increaseActivityScore(3);
        postRepository.save(post);
        eventPublisher.publish(
                new PostCreatedEvent(
                        new PostDto(post)
                )
        );
        return new RsData<>("200-1","%d번 쓰기 성공! 보안 팁:%s"
                .formatted(post.getId(),memberApiClient.getRandomSecureTip()),
                post); //응답값이 필요하므로 이벤트가 아닌 api 요청
    }
}

package com.back.boundedContext.post.in;

import com.back.boundedContext.post.app.PostFacade;
import com.back.boundedContext.post.domain.Post;
import com.back.boundedContext.post.domain.PostMember;
import com.back.global.dto.RsData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.annotation.Transactional;

@Configuration
@Slf4j
public class PostDataInit {
    private final PostDataInit self;
    private final PostFacade postFacade;

    public PostDataInit(
            @Lazy PostDataInit self,
            PostFacade postFacade
    ) {
        this.self = self;
        this.postFacade = postFacade;
    }

    //멤버데이터이닛 다음에 실행되도록 @Order(2)가 된다.
    @Bean
    @Order(2)
    public ApplicationRunner postDataInitApplicationRunner() {
        return args -> {
            self.makeBasePosts();
            self.makeBasePostComments();
        };
    }


    @Transactional
    public void makeBasePosts(){
        if (postFacade.count() > 0) return;
        PostMember user1Member = postFacade.findMemberByUsername("user1").get();
        PostMember user2Member = postFacade.findMemberByUsername("user2").get();
        PostMember user3Member = postFacade.findMemberByUsername("user3").get();//isPresent() 검사가 없는 'Optional.get()'

        RsData<Post> rs=postFacade.write(user1Member,"내용6","제목6");
        log.debug("===결과메세지"+rs.getMsg());

        Post post1= postFacade.write(user1Member,"내용1","제목1").getData();
        Post post2= postFacade.write(user1Member,"내용2","제목2").getData();
        Post post3= postFacade.write(user1Member,"내용3","제목3").getData();
        Post post4= postFacade.write(user2Member,"내용1","제목1").getData();
        Post post5= postFacade.write(user2Member,"내용2","제목2").getData();
        Post post6= postFacade.write(user3Member,"내용1","제목1").getData();

    }

    @Transactional
    public void makeBasePostComments(){
        PostMember user1Member = postFacade.findMemberByUsername("user1").get();
        PostMember user2Member = postFacade.findMemberByUsername("user2").get();
        PostMember user3Member = postFacade.findMemberByUsername("user3").get();

        Post post1= postFacade.findById(1).get();
        Post post2= postFacade.findById(2).get();
        Post post3= postFacade.findById(3).get();
        Post post4= postFacade.findById(4).get();

        if (post1.hasComments()) return;

        post1.addComment("댓글1",user1Member);
        post1.addComment("댓글2",user2Member);
        post1.addComment("댓글3",user3Member);
        post2.addComment("댓글4",user2Member);
        post2.addComment("댓글5",user2Member);
        post3.addComment("댓글6",user3Member);
        post3.addComment("댓글7",user1Member);
        post4.addComment("댓글8",user1Member);

    }
}

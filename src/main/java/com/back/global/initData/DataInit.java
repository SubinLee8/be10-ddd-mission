package com.back.global.initData;

import com.back.boundedContext.member.entity.Member;
import com.back.boundedContext.post.entity.Post;
import com.back.boundedContext.member.service.MemberService;
import com.back.boundedContext.post.service.PostService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.transaction.annotation.Transactional;

@Configuration //스프링 설정용 클래스
@Slf4j
public class DataInit {
    private final DataInit self;
    private final MemberService memberService;
    private final PostService postService;

    //자기자신의 프록시를 주입받고있기 때문에 @Lazy를 써야 순환문제가 일어나지 않음.
    public DataInit(@Lazy DataInit self, MemberService memberService, PostService postService) {
        this.self = self;
        this.memberService = memberService;
        this.postService=postService;
    }

    @Bean
    public ApplicationRunner baseInitDataRunner() {
        return args -> {
            self.makeBaseMembers();
            self.makeBasePosts();
            self.makeBasePostComments();
        };
    }

    //같은 클래스 안에서 자기 메서드를 부르면 프록시(트랜잭션을 동작하는 객체)를 건너뜀.
    //그래서 일부러 Spring이 만든 자기 자신의 프록시(self) 를 주입받아서 그걸로 호출


    @Transactional
    public void makeBaseMembers() {
        if (memberService
                .count() > 0) return;

        Member systemMember = memberService.join("system", "1234", "시스템");
        Member holdingMember = memberService.join("holding", "1234", "홀딩");
        Member adminMember = memberService.join("admin", "1234", "관리자");
        Member user1Member = memberService.join("user1", "1234", "유저1");
        Member user2Member = memberService.join("user2", "1234", "유저2");
        Member user3Member = memberService.join("user3", "1234", "유저3");
    }

    @Transactional
    public void makeBasePosts(){
        if (postService.count() > 0) return;
        Member user1Member = memberService.findByUsername("user1").get();
        Member user2Member = memberService.findByUsername("user2").get();
        Member user3Member = memberService.findByUsername("user3").get();//isPresent() 검사가 없는 'Optional.get()'

        Post post1=postService.write(user1Member,"내용1","제목1");
        Post post2=postService.write(user1Member,"내용2","제목2");
        Post post3=postService.write(user1Member,"내용3","제목3");
        Post post4=postService.write(user2Member,"내용1","제목1");
        Post post5=postService.write(user2Member,"내용2","제목2");
        Post post6=postService.write(user3Member,"내용1","제목1");

    }

    @Transactional
    public void makeBasePostComments(){
        Member user1Member = memberService.findByUsername("user1").get();
        Member user2Member = memberService.findByUsername("user2").get();
        Member user3Member = memberService.findByUsername("user3").get();

        Post post1=postService.findById(1).get();
        Post post2=postService.findById(2).get();
        Post post3=postService.findById(3).get();
        Post post4=postService.findById(4).get();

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

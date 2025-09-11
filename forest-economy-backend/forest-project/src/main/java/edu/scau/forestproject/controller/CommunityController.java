package edu.scau.forestproject.controller;

import edu.scau.forestproject.pojo.PageResult;
import edu.scau.forestproject.pojo.Result;
import edu.scau.forestproject.pojo.community.Post;
import edu.scau.forestproject.service.CommunityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/community")
public class CommunityController {
    @Autowired
    private CommunityService communityService;

    @GetMapping
    public Result getPosts(
        @RequestParam int page,
        @RequestParam int pageSize
    ) {
        log.info("Get communities for page {}", page);
        PageResult<Post> communityPageResult = communityService.getPostPage(page, pageSize);
        return Result.success(communityPageResult);
    }

    @PostMapping
    public Result createPost(@RequestBody Post post) {
        log.info("Add post {}", post.getTitle());
        communityService.createPost(post);
        return Result.success();
    }
}

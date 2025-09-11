package edu.scau.forestproject.service;

import edu.scau.forestproject.pojo.PageResult;
import edu.scau.forestproject.pojo.community.Post;

public interface CommunityService {

    PageResult<Post> getPostPage(int page, int pageSize);

    void createPost(Post post);
}

package edu.scau.forestproject.service;

import edu.scau.forestproject.pojo.PageResult;
import edu.scau.forestproject.pojo.community.Post;

public interface CommunityService {

    PageResult<Post> postPage(int page, int pageSize);

    void insert(Post post);
}

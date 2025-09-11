package edu.scau.forestproject.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import edu.scau.forestproject.mapper.CommunityMapper;
import edu.scau.forestproject.pojo.PageResult;
import edu.scau.forestproject.pojo.community.Post;
import edu.scau.forestproject.service.CommunityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class CommunityServiceImpl implements CommunityService {

    @Autowired
    private CommunityMapper communityMapper;


    @Override
    public PageResult<Post> getPostPage(int page, int pageSize) {
        log.info("开始分页，页码:{}, 每页数量:{}", page, pageSize);
        PageHelper.startPage(page, pageSize);
        List<Post> postList = communityMapper.getPostList();
        log.info("获取的信息{}", postList);
        PageInfo<Post> pageInfo = new PageInfo<>(postList);
        PageResult<Post> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setRows(postList);
        return pageResult;
    }

    @Override
    public void createPost(Post post) {
        LocalDateTime createDateTime = LocalDateTime.now();
        communityMapper.insertPost(post, createDateTime);
    }
}

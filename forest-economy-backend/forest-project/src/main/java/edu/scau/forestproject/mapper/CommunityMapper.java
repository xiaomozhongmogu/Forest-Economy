package edu.scau.forestproject.mapper;

import edu.scau.forestproject.pojo.community.Post;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface CommunityMapper {


    List<Post> getPostList();

    @Insert("Insert INTO  Community (title, content, postDate, authorId) values (#{post.title}, #{post.content}, #{createDateTime}, #{post.authorId})")
    void insertPost(Post post, LocalDateTime createDateTime);
}

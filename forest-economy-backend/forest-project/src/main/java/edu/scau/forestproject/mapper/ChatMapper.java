package edu.scau.forestproject.mapper;

import edu.scau.forestproject.pojo.conversation.Conversation;
import edu.scau.forestproject.pojo.message.Message;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ChatMapper {

    @Insert("INSERT INTO `forest-economy`.Conversation (id, user_id, title, created_at) VALUES (#{id}, #{conversation.userId}, #{conversation.title}, #{createDateTime})")
    void addConversation(Conversation conversation, LocalDateTime createDateTime, Integer id);

    @Insert("INSERT INTO `forest-economy`.Message (conversation_id, role, content, created_at) VALUES (#{message.conversationId}, #{message.role}, #{message.content}, #{createDateTime})")
    void addMessage(Message message, LocalDateTime createDateTime);

    @Select("select `forest-economy`.Conversation.id, `forest-economy`.Conversation.title from `forest-economy`.Conversation where user_id = #{userId} ORDER BY update_at DESC limit #{limit}")
    List<Conversation> getConversations(Integer userId, Integer limit);

    @Update("update `forest-economy`.Conversation set update_at = #{createDateTime} where id = #{message.conversationId}")
    void updateDateTime(Message message, LocalDateTime createDateTime);

    List<Message> getMessages(Integer conversationId);
}

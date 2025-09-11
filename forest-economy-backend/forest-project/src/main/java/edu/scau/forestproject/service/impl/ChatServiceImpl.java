package edu.scau.forestproject.service.impl;

import edu.scau.forestproject.mapper.ChatMapper;
import edu.scau.forestproject.pojo.conversation.Conversation;
import edu.scau.forestproject.pojo.message.Message;
import edu.scau.forestproject.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Slf4j
@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    private ChatMapper chatMapper;


    @Override
    public Conversation createConversation(Conversation conversation) {
        LocalDateTime createDateTime = LocalDateTime.now();
        Random random = new Random();
        int id = random.nextInt();
        conversation.setId(id);
        chatMapper.addConversation(conversation, createDateTime, id);
        return conversation;
    }

    @Override
    public void createMessage(Message message) {
        LocalDateTime createDateTime = LocalDateTime.now();
        chatMapper.addMessage(message, createDateTime);
        chatMapper.updateDateTime(message, createDateTime);
    }

    @Override
    public List<Conversation> getConversations(Integer userId, Integer limit) {
        List<Conversation> conversations = chatMapper.getConversations(userId, limit);
        return conversations;
    }

    @Override
    public List<Message> getMessages(Integer conversationId) {
        System.out.println("hihihi" + conversationId);
        List<Message> messages = chatMapper.getMessages(conversationId);
        return messages;
    }
}

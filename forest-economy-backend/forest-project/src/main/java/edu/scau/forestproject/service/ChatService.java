package edu.scau.forestproject.service;

import edu.scau.forestproject.pojo.conversation.Conversation;
import edu.scau.forestproject.pojo.message.Message;

import java.util.List;

public interface ChatService {

    Conversation createConversation(Conversation conversation);

    void createMessage(Message message);

    List<Conversation> getConversations(Integer userId, Integer limit);

    List<Message> getMessages(Integer conversationId);
}

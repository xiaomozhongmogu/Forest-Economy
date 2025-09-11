package edu.scau.forestproject.controller;

import edu.scau.forestproject.pojo.Result;
import edu.scau.forestproject.pojo.conversation.Conversation;
import edu.scau.forestproject.pojo.message.Message;
import edu.scau.forestproject.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
public class ChatController {
    @Autowired
    private ChatService chatService;

    @PostMapping("/conversation")
    public Result createConversation(@RequestBody Conversation conversation) {
        log.info("Creating conversation {}", conversation);
        Conversation resCovt = chatService.createConversation(conversation);
        return Result.success(resCovt);
    }

    @PostMapping("/message")
    public Result createMessage(@RequestBody Message message) {
        log.info("Creating message {}", message);
        chatService.createMessage(message);
        return Result.success();
    }

    @GetMapping("/conversations")
    public Result getConversations(@RequestParam("userId") Integer userId, @RequestParam("limit") Integer limit) {
        log.info("Getting conversations {}", userId);
        List<Conversation> conversations = chatService.getConversations(userId, limit);
        return Result.success(conversations);
    }

    @GetMapping("/messages/{conversationId}")
    public Result getMessages(@PathVariable("conversationId") Integer conversationId) {
        log.info("Getting messages {}", conversationId);
        List<Message> messages = chatService.getMessages(conversationId);
        return Result.success(messages);
    }
}

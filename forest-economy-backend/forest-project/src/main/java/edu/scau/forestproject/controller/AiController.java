package edu.scau.forestproject.controller;

import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AiController {

    @Autowired
    private OpenAiChatModel model;

    @RequestMapping("/ai")
    public String chat(String message) {
        String response = model.chat(message);
        return response;
    }
}

package com.springai.ai_chatbot.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ChatController {

//    private final ChatClient chatClient;

//    public ChatController(ChatModel chatModel){
//        this.chatClient= ChatClient.builder(chatModel).build();
//    }
//@PostMapping("/chat")
//public String chat(
//        @RequestBody String messageInput){
//    return chatClient.prompt().user(messageInput).call().content();
//}


    @Autowired
    private ChatModel chatModel;

    @PostMapping("/chat")
    public String chat(
            @RequestHeader(value = "AI-Model", defaultValue = "openai/gpt-oss-20b") String model,
            @RequestBody String messageInput){
                ChatClient chatClient= ChatClient.builder(chatModel).build();

        return chatClient.prompt().user(messageInput).options(OpenAiChatOptions.builder().model(model).temperature(1.0).maxTokens(5000).build()).call().content();
    }

}

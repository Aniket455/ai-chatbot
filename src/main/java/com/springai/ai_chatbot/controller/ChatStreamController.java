package com.springai.ai_chatbot.controller;

import com.springai.ai_chatbot.service.ModelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api")
public class ChatStreamController {
    private static final Logger log = LoggerFactory.getLogger(ChatStreamController.class);
    private final ModelService modelService;

    public ChatStreamController(ModelService modelService) {
        this.modelService = modelService;
    }

    //flux is a part of project reactor
    //flux is a stream of zero or more items
    //stream of text chunks
    // text/event-stream will tell spring
    //this is server sent events endpoint
    //handle streaming protocol automatically
    //stream?provider = gemini&model=gemini-2.5-flash
    @GetMapping (value = "/stream" , produces = "text/event-stream")
    public Flux<String> chatStream(
            @RequestParam(defaultValue = "openai") String provider,
            @RequestParam(required = false) String model,
            @RequestParam String messageInput) {
        log.info("===Request Received==");
        log.info("AI-Provider: {}", provider);
        log.info("AI-Model: {}", model);
        log.info("Message: {}", messageInput);
        //add user message to converstion history
        //get conversation history with token limit
        //send message and history to the api call to ai
        //ai response will be saved to converstion history
        //response will be shown to user

        //storage (in memeory)
        //conversation id
        //token management
        ChatClient chatClient = modelService.getChatClient(provider);
        log.info("ChatClient class: {}", chatClient.getClass().getName());
        log.info("chatClient: {}", chatClient);
        if (model != null && !model.isEmpty()) {
            log.info("Using custom model override : {}", model);
            return chatClient
                    .prompt()//start building the prompt
                    .user(messageInput)//add a user message
                    .options(OpenAiChatOptions
                            .builder()
                            .model(model)
                            .temperature(1.0)
//                                    .maxTokens(5000)
                            .build())
                    .stream()// execute the request
                    .content();//extract the text response

        }

        {
            log.info("Model: {}", model);
            return chatClient
                    .prompt()//start building the prompt
                    .user(messageInput)//add a user message
                    .stream()// execute the request
                    .content();//extract the text response

        }

    }
}

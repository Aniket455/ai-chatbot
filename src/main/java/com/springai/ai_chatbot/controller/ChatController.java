package com.springai.ai_chatbot.controller;

import com.springai.ai_chatbot.service.ModelService;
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


//    @Autowired
//    private ChatModel chatModel;
//
//    @PostMapping("/chat")
//    public String chat(
//            @RequestHeader(value = "AI-Model", defaultValue = "openai/gpt-oss-20b") String model,
//            @RequestBody String messageInput){
//                ChatClient chatClient= ChatClient.builder(chatModel).build();
//
//        return chatClient.prompt().user(messageInput).options(OpenAiChatOptions.builder().model(model).temperature(1.0).maxTokens(5000).build()).call().content();
//    }

    // multi-provider-strategy
//    2 ways to do
    //openai and gemini
    // 1.  add open ai dependency (implemented)
    //      add gemini dependency

    //2. if gemini support openai then dont add dependency

    @Autowired
    private ChatModel chatModel;

    @Autowired
    private ModelService modelService;

    @PostMapping("/chat")
    public String chat(
            @RequestHeader(value = "AI-Provider", defaultValue = "openai")String provider,
            @RequestHeader(value = "AI-Model", defaultValue = "openai/gpt-oss-20b") String model,
            @RequestBody String messageInput){
                ChatClient chatClient= modelService.getChatClient(provider);
                if (model!= null && !model.isEmpty()){
                    return chatClient
                            .prompt()//start building the prompt
                            .user(messageInput)//add a user message
                            .options(OpenAiChatOptions
                                    .builder()
                                    .model(model)
                                    .temperature(1.0)
//                                    .maxTokens(5000)
                                    .build())
                            .call()// execute the request
                            .content();//extract the text response

                }

        {
            return chatClient
                    .prompt()//start building the prompt
                    .user(messageInput)//add a user message
                    .call()// execute the request
                    .content();//extract the text response

        }

    }
}

package com.springai.ai_chatbot.controller;

import com.springai.ai_chatbot.service.ConversationService;
import com.springai.ai_chatbot.service.ModelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/conversation")
public class ConversationController {

    private static final Logger log = LoggerFactory.getLogger(ConversationController.class);

    @Autowired
    private ModelService modelService;

    @Autowired
    private ConversationService conversationService;

    /**
     * Process a chat message within a specific conversation context.
     *
     * @param conversationId Unique session identifier
     * @param provider       AI provider (default: openai)
     * @param model          Optional model override
     * @param message        User input text
     * @return Map containing the AI response and session metadata
     */
    @PostMapping("/{conversationId}")
    public Map<String, Object> chat(
            @PathVariable String conversationId,
            @RequestHeader(value = "AI-Provider", defaultValue = "openai") String provider,
            @RequestHeader(value = "AI-Model", required = false) String model,
            @RequestBody String message) {

        if (!"openai".equalsIgnoreCase(provider) && (model == null || model.isEmpty())) {
            return Map.of("error", true, "message", "AI-Model header is required for provider: " + provider);
        }

        // Persist user message and retrieve context-aware history (truncated if necessary)
        conversationService.addUserMessage(conversationId, message);
        List<Message> history = conversationService.getRecentMessages(conversationId);

        log.info("Processing request for provider: {}, model: {}", provider, model);

        ChatClient chatClient = modelService.getChatClient(provider);
        var promptSpec = chatClient.prompt().messages(history);

        if (model != null && !model.isEmpty()) {
            promptSpec = promptSpec.options(
                    OpenAiChatOptions.builder().model(model).temperature(1.0).build()
            );
        }

        // Execute request and capture metadata
        ChatResponse response = promptSpec.call().chatResponse();
        String aiResponse = response.getResult().getOutput().toString();

        conversationService.addAssistantMessage(conversationId, aiResponse);

        Map<String, Object> stats = conversationService.getConversationInfo(conversationId);
        return Map.of(
                "conversationId", conversationId,
                "response", aiResponse,
                "messageCount", stats.get("messageCount"),
                "totalTokens", stats.get("totalTokens")
        );
    }

    /**
     * Get metadata about a conversation without retrieving full history.
     */
    @GetMapping("/{conversationId}/info")
    public Map<String, Object> getInfo(@PathVariable String conversationId) {
        return conversationService.getConversationInfo(conversationId);
    }

    /**
     * Retrieve the full conversation history.
     */
    @GetMapping("/{conversationId}/history")
    public Map<String, Object> getHistory(@PathVariable String conversationId) {
        List<Message> messages = conversationService.getMessages(conversationId);

        return Map.of(
                "conversationId", conversationId,
                "messages", messages.stream()
                        .map(msg -> Map.of(
                                "role", msg.getMessageType().getValue(),
                                "content", msg.toString()
                        ))
                        .toList()
        );
    }

    /**
     * Clear/delete a conversation's history.
     */
    @DeleteMapping("/{conversationId}")
    public Map<String, Object> clearConversation(@PathVariable String conversationId) {
        conversationService.clearConversation(conversationId);
        return Map.of(
                "message", "Conversation cleared",
                "conversationId", conversationId
        );
    }

    /**
     * List all active conversations.
     */
    @GetMapping("/list")
    public Map<String, Object> listConversations() {
        return Map.of(
                "conversations", conversationService.listConversations()
        );
    }
}

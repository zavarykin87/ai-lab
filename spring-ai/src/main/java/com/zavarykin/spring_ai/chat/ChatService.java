package com.zavarykin.spring_ai.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;

import com.zavarykin.spring_ai.tools.DeveloperTools;
import com.zavarykin.spring_ai.tools.TaskTools;
import com.zavarykin.spring_ai.tools.WeatherTools;

import reactor.core.publisher.Flux;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(
        ChatClient.Builder builder,
        ChatMemory chatMemory,
        DeveloperTools developerTools,
        TaskTools taskTools,
        WeatherTools weatherTools
    ) {
        this.chatClient = builder.defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
        .defaultTools(developerTools, taskTools, weatherTools)
        .build();
    }

    public String chat(String conversationId, String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }

    public Flux<String> stream(String conversationId, String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream()
                .content();
    }
}

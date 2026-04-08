package com.trackmind.config;

import com.trackmind.agent.DeliveryAgent;
import com.trackmind.tools.*;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.memory.chat.InMemoryChatMemoryStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LangChain4jConfig {

    // ================================================================
    // CHANGE THIS: These values come from application.yml
    // Update application.yml with your actual keys
    // ================================================================
    @Value("${groq.api-key}")
    private String groqApiKey;

    @Value("${groq.base-url}")
    private String groqBaseUrl;

    @Value("${groq.model}")
    private String groqModel;

    @Value("${groq.temperature}")
    private double temperature;

    /**
     * LLM Configuration
     * Using Groq's OpenAI-compatible endpoint with Llama 3.3 70B
     * CHANGE THIS: If you want to use a different LLM provider,
     * replace OpenAiChatModel with the appropriate LangChain4j model class
     */
    @Bean
    public ChatLanguageModel chatLanguageModel() {

        return OpenAiChatModel.builder()
                .baseUrl(groqBaseUrl)           // CHANGE THIS (in application.yml)
                .apiKey(groqApiKey)             // CHANGE THIS (in application.yml)
                .modelName(groqModel)           // CHANGE THIS (in application.yml)
                .temperature(0.3)       // 0.0 = deterministic responses
                .maxTokens(512)
                .build();
    }

    /**
     * Chat Memory Provider
     * Stores conversation history per session in memory
     * For production: replace InMemoryChatMemoryStore with MongoDB-backed store
     */
    @Bean
    public dev.langchain4j.memory.ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .maxMessages(20)
                .chatMemoryStore(new InMemoryChatMemoryStore())
                .build();
    }

    /**
     * DeliveryAgent Bean - wires LLM + all tools together
     * This is the main AI agent for the application
     */
    @Bean
    public DeliveryAgent deliveryAgent(
            ChatLanguageModel chatLanguageModel,
            OrderLookupTool orderLookupTool,
            ETAPredictionTool etaPredictionTool,
            WeatherTool weatherTool,
            TrafficTool trafficTool,
            PolicyConsultTool policyConsultTool,
            NotificationTool notificationTool) {

        return AiServices.builder(DeliveryAgent.class)
                .chatLanguageModel(chatLanguageModel)
                .chatMemory(chatMemory())
                .tools(
                    orderLookupTool,
                    etaPredictionTool,
                    weatherTool,
                    trafficTool,
                    policyConsultTool,
                    notificationTool
                )
                .build();
    }
}

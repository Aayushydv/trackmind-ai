package com.trackmind.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

// ================================================================
// TOOL 5: POLICY CONSULTATION (RAG)
// Semantic search over policy.txt vectorized in Milvus
// ================================================================
@Slf4j
@Component
@RequiredArgsConstructor
public class PolicyConsultTool {

    private final ContentRetriever policyContentRetriever;

    @Tool("Search delivery policy documents for information about refunds, delays, " +
          "rescheduling, missed deliveries, and terms & conditions. " +
          "Use this for any policy-related customer questions.")
    public String consultPolicy(
            @P("Customer's policy question in natural language") String question) {

        log.info("RAG policy query: {}", question);

        try {
            List<Content> results = policyContentRetriever.retrieve(Query.from(question));

            if (results.isEmpty()) {
                return "No relevant policy found for: " + question +
                       ". Please contact customer support for assistance.";
            }

            return results.stream()
                    .map(c -> c.textSegment().text())
                    .limit(5)
                    .collect(Collectors.joining("\n---\n"));

        } catch (Exception e) {
            log.error("RAG query failed: {}", e.getMessage());
            return "Policy lookup is temporarily unavailable. " +
                   "Please contact support at support@trackmind.com";
        }
    }
}

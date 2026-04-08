package com.trackmind.rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

/**
 * Runs once at application startup
 * Loads policy.txt → splits into chunks → embeds with Ollama → stores in Milvus
 *
 * This is equivalent to vectorisation.py in LogiNexus
 */

@Component
public class PolicyVectorizer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PolicyVectorizer.class);
    private final EmbeddingStoreIngestor embeddingStoreIngestor;

    public PolicyVectorizer(EmbeddingStoreIngestor embeddingStoreIngestor) {
        this.embeddingStoreIngestor = embeddingStoreIngestor;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("Starting policy vectorization...");
        try {
            // Load policy.txt from src/main/resources/data/policy.txt
            Path policyPath = new ClassPathResource("data/policy.txt").getFile().toPath();
            Document document = FileSystemDocumentLoader.loadDocument(policyPath);

            // Ingest: split → embed → store in Milvus
            embeddingStoreIngestor.ingest(document);

            log.info(" Policy document vectorized and stored in Milvus successfully.");
        } catch (Exception e) {
            // Don't crash the app if vectorization fails — just log a warning
            log.warn("Policy vectorization failed: {}. RAG will be unavailable.", e.getMessage());
            log.warn("Make sure Milvus is running and Ollama has nomic-embed-text pulled.");
        }
    }
}

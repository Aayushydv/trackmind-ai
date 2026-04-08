package com.trackmind.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.milvus.MilvusEmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
//import dev.langchain4j.store.embedding.EmbeddingStoreContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VectorStoreConfig {

    // ================================================================
    // CHANGE THIS: All values come from application.yml
    // ================================================================
    @Value("${milvus.host}")
    private String milvusHost;          // CHANGE THIS in application.yml

    @Value("${milvus.port}")
    private int milvusPort;             // CHANGE THIS in application.yml

    @Value("${milvus.collection-name}")
    private String collectionName;      // CHANGE THIS in application.yml

    @Value("${milvus.dimension}")
    private int dimension;              // Must match embedding model output size

    @Value("${ollama.base-url}")
    private String ollamaBaseUrl;       // CHANGE THIS in application.yml

    @Value("${ollama.embedding-model}")
    private String embeddingModelName;  // CHANGE THIS in application.yml

    /**
     * Embedding Model
     * Using Ollama locally with nomic-embed-text (768 dimensions)
     * CHANGE THIS: If using OpenAI embeddings, replace with OpenAiEmbeddingModel
     *
     * To pull the model: ollama pull nomic-embed-text
     */
    @Bean
    public EmbeddingModel embeddingModel() {
        return OllamaEmbeddingModel.builder()
                .baseUrl(ollamaBaseUrl)             // CHANGE THIS (in application.yml)
                .modelName(embeddingModelName)      // CHANGE THIS (in application.yml)
                .build();
    }

    /**
     * Milvus Vector Store
     * CHANGE THIS: Update host/port in application.yml if Milvus is on a different machine
     * Run Milvus locally: docker run -d --name milvus -p 19530:19530 milvusdb/milvus:latest standalone
     */
    @Bean
    public EmbeddingStore<TextSegment> milvusEmbeddingStore() {
        return MilvusEmbeddingStore.builder()
                .host(milvusHost)                   // CHANGE THIS (in application.yml)
                .port(milvusPort)                   // CHANGE THIS (in application.yml)
                .collectionName(collectionName)     // CHANGE THIS (in application.yml)
                .dimension(dimension)               // Must match embedding model
                .build();
    }

    /**
     * Document Ingestor
     * Splits policy.txt into chunks and stores embeddings in Milvus
     * Chunk size 1000, overlap 200 — same strategy as LogiNexus Python version
     */
    @Bean
    public EmbeddingStoreIngestor embeddingStoreIngestor(
            EmbeddingModel embeddingModel,
            EmbeddingStore<TextSegment> milvusEmbeddingStore) {

        return EmbeddingStoreIngestor.builder()
                .documentSplitter(DocumentSplitters.recursive(1000, 200))
                .embeddingModel(embeddingModel)
                .embeddingStore(milvusEmbeddingStore)
                .build();
    }

    /**
     * Content Retriever for RAG
     * Used by PolicyConsultTool to do semantic search over policy docs
     */
    @Bean
    public ContentRetriever policyContentRetriever(
            EmbeddingStore<TextSegment> milvusEmbeddingStore,
            EmbeddingModel embeddingModel) {

        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(milvusEmbeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(4)          // Return top 4 most relevant chunks
                .minScore(0.5)          // Minimum similarity threshold
                .build();
    }
}

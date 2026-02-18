package com.groupsoft.ei.service;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EnterpriseAiService {

    private final EmbeddingModel embeddingModel;
    private final PgVectorEmbeddingStore embeddingStore;

    public EnterpriseAiService(EmbeddingModel embeddingModel, @Lazy PgVectorEmbeddingStore embeddingStore) {
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
    }

    public String resolveAndTrain(String rawHeader) {
        Embedding queryEmbedding = embeddingModel.embed(rawHeader).content();
        // Retrieve the top 1 match from local PGVector DB
        List<EmbeddingMatch<TextSegment>> matches = embeddingStore.findRelevant(queryEmbedding, 1);

        if (!matches.isEmpty() && matches.get(0).score() > 0.70) {
            String sapTarget = matches.get(0).embedded().text().split(":::")[0].trim();
            
            // Auto-Training: If it's a strong match but a new variant, save it back
            if (matches.get(0).score() < 0.98) {
                train(rawHeader, sapTarget);
            }
            return sapTarget;
        }
        return "UNMAPPED";
    }

    public void train(String alias, String sapTarget) {
        String content = sapTarget + " ::: " + alias.toLowerCase();
        TextSegment segment = TextSegment.from(content);
        embeddingStore.add(embeddingModel.embed(segment).content(), segment);
    }
}
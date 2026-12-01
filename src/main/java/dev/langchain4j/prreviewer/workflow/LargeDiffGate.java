package dev.langchain4j.prreviewer.workflow;

import dev.langchain4j.agentic.declarative.ActivationCondition;
import dev.langchain4j.agentic.declarative.ConditionalAgent;
import dev.langchain4j.prreviewer.app.ActiveReview;
import dev.langchain4j.prreviewer.keys.Keys;
import dev.langchain4j.prreviewer.model.RawFinding;
import dev.langchain4j.prreviewer.model.ReviewOptions;
import io.quarkiverse.langchain4j.agentic.runtime.CdiBean;
import java.util.List;

/** Reviews in chunks the files of a very large pull request that did not fit in the main diff. */
public interface LargeDiffGate {

    @ConditionalAgent(name = "largeDiffGate", description = "Reviews the left-out files of a very large pull request",
            outputKey = Keys.CHUNK_FINDINGS, subAgents = ChunkedReview.class)
    List<List<RawFinding>> review(List<String> diffChunks);

    @ActivationCondition(value = ChunkedReview.class, description = "files were left out of the main diff")
    static boolean hasChunks(List<String> diffChunks, ReviewOptions options, @CdiBean ActiveReview review) {
        if (diffChunks.isEmpty()) {
            return false;
        }
        if (review.ledger().exceeded(options.maxCostUsd())) {
            review.ledger().noteCapSkip("chunked review of " + diffChunks.size() + " left-out parts");
            return false;
        }
        return true;
    }
}

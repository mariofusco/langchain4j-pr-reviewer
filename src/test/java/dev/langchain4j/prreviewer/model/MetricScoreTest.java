package dev.langchain4j.prreviewer.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

class MetricScoreTest {

    // like the structured-output parser: null for a primitive is refused
    private static final ObjectMapper JSON = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    @Test
    void aMetricWithoutAScoreIsNotApplicable() throws Exception {
        // the scorer answered null for the score of one metric: the whole review used to fail on it
        ScoreCard card = JSON.readValue("""
                {"metrics": [
                   {"metric": "CORRECTNESS", "applicable": true, "score": 8.5, "rationale": "No credible defect."},
                   {"metric": "API_AND_DOCS", "applicable": false, "score": null, "rationale": "No public API is affected."},
                   {"metric": "PR_HYGIENE", "applicable": true, "rationale": "Adequate."}],
                 "proposedVerdict": "COMMENT", "verdictReasoning": "Fine.", "confidence": 0.8}
                """, ScoreCard.class);

        assertThat(card.metrics()).containsExactly(
                new MetricScore(Metric.CORRECTNESS, true, 8.5, "No credible defect."),
                new MetricScore(Metric.API_AND_DOCS, false, 0.0, "No public API is affected."),
                new MetricScore(Metric.PR_HYGIENE, false, 0.0, "Adequate."));
    }
}

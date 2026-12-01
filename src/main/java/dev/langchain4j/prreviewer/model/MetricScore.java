package dev.langchain4j.prreviewer.model;

/**
 * The score of one metric.
 *
 * <p>{@code score} is boxed so that a model that leaves it out, or answers {@code null}, loses only that metric and not
 * the whole score card: the JSON mapper refuses {@code null} for a primitive. The compact constructor, which the mapper
 * calls, marks such a metric not applicable, so the accessor never returns {@code null}.
 *
 * @param applicable false when the metric does not apply to this pull request (its score is then ignored), or when
 *                   the model gave no score
 * @param score      from 0.0 to 10.0
 */
public record MetricScore(Metric metric, boolean applicable, Double score, String rationale) {

    public MetricScore {
        if (score == null) {
            applicable = false;
            score = 0.0;
        }
    }

    public MetricScore withScore(double newScore, String newRationale) {
        return new MetricScore(metric, applicable, newScore, newRationale);
    }
}

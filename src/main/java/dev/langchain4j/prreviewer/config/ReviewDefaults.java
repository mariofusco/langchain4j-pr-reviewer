package dev.langchain4j.prreviewer.config;

import dev.langchain4j.prreviewer.model.ReviewOptions;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** The review options built from the configured defaults. */
@ApplicationScoped
public class ReviewDefaults {

    @Inject
    ReviewerConfig config;

    public ReviewOptions options() {
        return new ReviewOptions(config.deep(), config.maxFiles(), config.maxDiffTokens(), config.modelTier().orElse(null),
                config.maxDebates(), config.routerThreshold().orElse(config.decisionModel().defaultRouterThreshold()),
                config.maxCost(), config.maxChunks(), config.provider(), config.decisionModel());
    }

    public ReviewerConfig config() {
        return config;
    }
}

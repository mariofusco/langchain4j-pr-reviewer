package dev.langchain4j.prreviewer.models;

import dev.langchain4j.agentic.scope.AgenticScope;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.prreviewer.app.ActiveReview;
import dev.langchain4j.prreviewer.config.ReviewDefaults;
import dev.langchain4j.prreviewer.keys.Keys;
import dev.langchain4j.prreviewer.keys.ScopeState;
import dev.langchain4j.prreviewer.model.ModelProvider;
import dev.langchain4j.prreviewer.model.ModelTier;
import dev.langchain4j.prreviewer.model.ReviewOptions;
import dev.langchain4j.prreviewer.observability.CostLedger;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.function.Predicate;

/**
 * Scope-driven model selection, the {@code @CdiBean} parameter of the {@code @ChatModelSupplier} of every AI agent:
 * the default tier, escalated when the scope shows evidence for it, unless a tier is forced or the soft cost cap is
 * reached. The provider comes from the review options. The suppliers are also called once while the system is built,
 * without a scope: then the default provider's base tier is returned.
 */
@ApplicationScoped
public class ModelSelection {

    @Inject
    ModelCatalog catalog;

    @Inject
    ActiveReview review;

    @Inject
    ReviewDefaults defaults;

    public ChatModel fixed(AgenticScope scope, ModelTier tier) {
        return select(scope, null, tier, tier, s -> false);
    }

    /** Like {@link #fixed}, for an agent that calls tools. */
    public ChatModel fixedForTools(AgenticScope scope, ModelTier tier) {
        return selectForTools(scope, null, tier, tier, s -> false);
    }

    public ChatModel select(AgenticScope scope, String agent, ModelTier base, ModelTier escalated,
                            Predicate<AgenticScope> trigger) {
        return catalog.chatModel(provider(scope), tier(scope, agent, base, escalated, trigger));
    }

    /** Like {@link #select}, for an agent that calls tools. */
    public ChatModel selectForTools(AgenticScope scope, String agent, ModelTier base, ModelTier escalated,
                                    Predicate<AgenticScope> trigger) {
        return catalog.toolModel(provider(scope), tier(scope, agent, base, escalated, trigger));
    }

    ModelTier tier(AgenticScope scope, String agent, ModelTier base, ModelTier escalated,
                   Predicate<AgenticScope> trigger) {
        if (scope == null) {
            return base;
        }
        ReviewOptions options = ScopeState.read(scope, Keys.OPTIONS);
        if (options != null && options.forcedTier() != null) {
            return options.forcedTier();
        }
        if (escalated == base || !trigger.test(scope)) {
            return base;
        }
        CostLedger ledger = review.ledger();
        if (options != null && ledger.exceeded(options.maxCostUsd())) {
            ledger.noteCapSkip("model escalation of " + agent);
            return base;
        }
        return escalated;
    }

    private ModelProvider provider(AgenticScope scope) {
        ReviewOptions options = scope == null ? null : ScopeState.read(scope, Keys.OPTIONS);
        return options != null ? options.provider() : defaults.options().provider();
    }
}

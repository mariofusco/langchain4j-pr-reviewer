package dev.langchain4j.prreviewer.hitl;

import dev.langchain4j.agentic.declarative.HumanInTheLoop;
import dev.langchain4j.prreviewer.app.ActiveReview;
import dev.langchain4j.prreviewer.keys.Keys;
import dev.langchain4j.prreviewer.model.PrSummary;
import dev.langchain4j.prreviewer.model.PullRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;

/** Human in the loop: asks the generated clarification questions at the console. */
@ApplicationScoped
public class HumanClarification {

    @Inject
    ActiveReview review;

    // the declarative human-in-the-loop reads outputKey only, not typedOutputKey: use the key's name
    @HumanInTheLoop(name = "humanClarification",
            description = "Asks the human reviewer the clarification questions and collects guidance for the reviewers",
            outputKey = Keys.REVIEWER_GUIDANCE)
    public String ask(PullRequest pullRequest, PrSummary prSummary, List<String> clarificationQuestions) {
        return review.console().askClarifications(pullRequest, prSummary, clarificationQuestions);
    }
}

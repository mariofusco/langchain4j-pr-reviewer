package dev.langchain4j.prreviewer.hitl;

import dev.langchain4j.agentic.declarative.HumanInTheLoop;
import dev.langchain4j.prreviewer.app.ActiveReview;
import dev.langchain4j.prreviewer.keys.Keys;
import dev.langchain4j.prreviewer.model.ApprovalDecision;
import dev.langchain4j.prreviewer.model.Finding;
import dev.langchain4j.prreviewer.model.ReviewOptions;
import dev.langchain4j.prreviewer.model.ReviewReport;
import dev.langchain4j.prreviewer.observability.CostLedger;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;

/** Human in the loop: shows the report and asks to approve, edit, contest or drop findings, or reject. */
@ApplicationScoped
public class HumanApproval {

    @Inject
    ActiveReview review;

    @HumanInTheLoop(name = "humanApproval",
            description = "Shows the report to the human reviewer and asks to approve, edit, contest or drop findings, or reject",
            outputKey = Keys.APPROVAL)
    public ApprovalDecision ask(ReviewReport reviewReport, List<Finding> findings, ReviewOptions options) {
        CostLedger ledger = review.ledger();
        return review.console().askApproval(reviewReport, findings.stream().filter(Finding::active).toList(),
                ledger.total(), options.maxCostUsd(), !ledger.exceeded(options.maxCostUsd()));
    }
}

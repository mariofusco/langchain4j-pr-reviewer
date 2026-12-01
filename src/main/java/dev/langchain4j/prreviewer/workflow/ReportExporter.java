package dev.langchain4j.prreviewer.workflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import dev.langchain4j.agentic.Agent;
import dev.langchain4j.agentic.scope.AgenticScope;
import dev.langchain4j.prreviewer.app.ActiveReview;
import dev.langchain4j.prreviewer.keys.Keys;
import dev.langchain4j.prreviewer.model.ApprovalDecision;
import dev.langchain4j.prreviewer.model.ReviewReport;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Non-AI agent, last of the system: renders the final report with the final cost, and writes {@code report.md} and
 * {@code report.json}, unless the reviewer rejected it. Nothing is ever written to GitHub.
 */
@ApplicationScoped
public class ReportExporter {

    private static final Logger LOG = LoggerFactory.getLogger(ReportExporter.class);
    private static final ObjectMapper JSON = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    @Inject
    ActiveReview review;

    @Inject
    ReportAssembler assembler;

    @Agent(name = "reportExporter", description = "Writes the final report to report.md and report.json",
            outputKey = Keys.FINAL_REPORT)
    public ReviewReport export(AgenticScope scope, ReviewReport reviewReport, ApprovalDecision approval) {
        ReviewReport report = assembler.assemble(scope);
        if (approval.decision() == ApprovalDecision.Decision.REJECTED) {
            LOG.info("The reviewer rejected the report: nothing is written");
            return report;
        }
        Path dir = review.current().orElseThrow().outputDir();
        try {
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("report.md"), report.markdown(), StandardCharsets.UTF_8);
            JSON.writeValue(dir.resolve("report.json").toFile(), report);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write the report to " + dir, e);
        }
        LOG.info("Report written to {}", dir.toAbsolutePath());
        return report;
    }
}

package dev.langchain4j.prreviewer.github;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.prreviewer.keys.Keys;
import dev.langchain4j.prreviewer.model.PullRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** Non-AI agent: fetches the pull request from GitHub. */
@ApplicationScoped
public class PrFetcher {

    @Inject
    GitHubReads github;

    @Agent(name = "prFetcher",
            description = "Fetches the pull request, its diff, commits, checks, reviews and linked issue from GitHub",
            outputKey = Keys.PULL_REQUEST)
    public PullRequest fetch(String prUrl) {
        return new PullRequestReader(github).read(PrUrl.parse(prUrl));
    }
}

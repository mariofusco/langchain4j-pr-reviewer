package dev.langchain4j.prreviewer.models;

import dev.langchain4j.model.anthropic.AnthropicChatModel.AnthropicChatModelBuilder;
import dev.langchain4j.model.chat.Capability;
import io.quarkiverse.langchain4j.ModelBuilderCustomizer;
import io.quarkiverse.langchain4j.ModelName;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

/**
 * Native structured output for agents returning records and lists on the Anthropic models: every named model declares
 * the JSON schema capability, without a default response format, so agents returning text stay unaffected. The
 * Anthropic configuration offers the capability only together with a JSON response format, and customizers apply only
 * to the model their {@link ModelName} names, hence one producer per named model. The OpenAI-compatible models declare
 * it in {@code application.properties}, with {@code response-format=json_schema}.
 */
@ApplicationScoped
public class StructuredOutput {

    @Produces
    @ModelName("anthropic-economy")
    ModelBuilderCustomizer<AnthropicChatModelBuilder> anthropicEconomy() {
        return anthropic();
    }

    @Produces
    @ModelName("anthropic-standard")
    ModelBuilderCustomizer<AnthropicChatModelBuilder> anthropicStandard() {
        return anthropic();
    }

    @Produces
    @ModelName("anthropic-premium")
    ModelBuilderCustomizer<AnthropicChatModelBuilder> anthropicPremium() {
        return anthropic();
    }

    private static ModelBuilderCustomizer<AnthropicChatModelBuilder> anthropic() {
        return builder -> builder.supportedCapabilities(Capability.RESPONSE_FORMAT_JSON_SCHEMA);
    }
}

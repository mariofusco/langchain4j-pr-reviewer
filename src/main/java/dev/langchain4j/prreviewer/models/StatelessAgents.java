package dev.langchain4j.prreviewer.models;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import java.util.List;

/**
 * Keeps the agents stateless. Quarkus registers every agent as an AI service backed by the default chat memory
 * provider, with one memory per agent: without this provider an agent invoked again, in the next round of a loop, for
 * the next debate or, off the request context, for the next review of the same process, would read its earlier
 * conversations. The memory it provides keeps nothing; Quarkus still buffers the messages of one invocation, so tool
 * loops see their own exchange.
 */
@ApplicationScoped
public class StatelessAgents {

    @Produces
    @ApplicationScoped
    ChatMemoryProvider noConversationMemory() {
        return NoMemory::new;
    }

    private record NoMemory(Object id) implements ChatMemory {

        @Override
        public void add(ChatMessage message) {}

        @Override
        public List<ChatMessage> messages() {
            return List.of();
        }

        @Override
        public void clear() {}
    }
}

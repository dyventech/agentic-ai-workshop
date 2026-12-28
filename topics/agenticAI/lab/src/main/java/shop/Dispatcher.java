package shop;

import dev.langchain4j.service.*;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
@RegisterAiService(chatMemoryProviderSupplier = RegisterAiService.NoChatMemoryProviderSupplier.class)
@SystemMessage("""
        Pick one next action for a quote draft. QUOTE first. If delivery is requested,
        FORECAST next. Retry a TIMEOUT once. STOP on REVIEW, after two timeouts, or when ready.
        Never approve or send an order. Return only the requested action.
        """)
public interface Dispatcher {
    enum Action { QUOTE, FORECAST, STOP }
    record Step(Action action) {
        public Step {
            java.util.Objects.requireNonNull(action, "Missing planner action");
        }
    }
    @UserMessage("Current order state: {{state}}")
    Step next(@V("state") Desk.State state);
}

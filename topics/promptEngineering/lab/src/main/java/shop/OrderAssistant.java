package shop;

import dev.langchain4j.service.*;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
@RegisterAiService(chatMemoryProviderSupplier = RegisterAiService.NoChatMemoryProviderSupplier.class)
@SystemMessage("{{prompt}}")
public interface OrderAssistant {
    Result<String> plain(@V("prompt") String prompt, @UserMessage String message);

    Result<Order> structured(@V("prompt") String prompt, @UserMessage String message);
}

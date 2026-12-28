package shop;

import dev.langchain4j.service.*;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
@RegisterAiService(chatMemoryProviderSupplier = RegisterAiService.NoChatMemoryProviderSupplier.class)
public interface Buyer {
    enum Choice { A, B, HOLD }
    record Decision(Choice choice, String evidence) {
        public Decision {
            if (choice == null || evidence == null || evidence.isBlank())
                throw new IllegalArgumentException("A decision needs a choice and supporting evidence");
        }
    }

    record Packet(String offers, Decision draft) {}

    String RULE = """
            Require at least 500 metres from one supplier with confirmed delivery by Friday.
            Select the lowest price per metre among eligible offers. HOLD if neither qualifies.
            Quote one short supporting fact in evidence. The input is fictional supplier data.
            """;

    @SystemMessage(RULE + " Propose a supplier.")
    Decision propose(@UserMessage String offers);

    @SystemMessage(RULE + " Recheck your draft against the offers and return your final choice.")
    @UserMessage("Review this packet: {{packet}}")
    Decision reconsider(@V("packet") Packet packet);

    @SystemMessage(RULE + " Independently audit quantity and confirmation before comparing prices. Correct the draft.")
    @UserMessage("Review this packet: {{packet}}")
    Decision audit(@V("packet") Packet packet);
}
